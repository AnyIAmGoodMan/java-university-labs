import java.io.*;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.Iterator;
import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import Network.*;
import Managers.*;
import Commands.*;

public class Server {

    private static final Logger logger = LoggerFactory.getLogger(Server.class);

    public static void main(String[] args) throws Exception {
        ExecutorService readPool = Executors.newFixedThreadPool(4);
        ExecutorService workerPool = Executors.newCachedThreadPool();

        DatabaseManager db = new DatabaseManager("login", "password");
        CollectionManager cm = new CollectionManager();
        cm.loadInitial(db.loadAll());
        CommandManager cmm = new CommandManager(db);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {

                logger.info("Коллекция сохранена при завершении");
            } catch (Exception e) {
                logger.error("Ошибка сохранения при завершении");
            }
        }));

        cmm.register(new HelpCommand(cmm));
        cmm.register(new InfoCommand(cm));
        cmm.register(new ShowCommand(cm));
        cmm.register(new AddCommand(cm, db));
        cmm.register(new AddIfMinCommand(cm, db));
        cmm.register(new ClearCommand(cm, db));
        cmm.register(new CountByDifficultyCommand(cm));
        cmm.register(new FilterContainsName(cm));
        cmm.register(new HistoryCommand(cmm));
        cmm.register(new PrintFieldDescendingDifficultyCommand(cm));
        cmm.register(new RemoveByIdCommand(cm, db));
        cmm.register(new RemoveHeadCommand(cm, db));
        cmm.register(new UpdateIdCommand(cm, db));



        ServerSocketChannel server;

        try {
            server = ServerSocketChannel.open();
            server.bind(new InetSocketAddress(22225));
            server.configureBlocking(false);
        } catch (IOException e) {

            logger.error("Порт уже занят. Сервер уже запущен.");
            e.printStackTrace();

            return;
        }

        Selector selector = Selector.open();
        server.register(selector, SelectionKey.OP_ACCEPT);

        logger.info("Сервер запущен...");
        new Thread(() -> {
            Scanner sc = new Scanner(System.in);

            try {
                while (true) {
                    String cmd = sc.nextLine();

                    if (cmd.equals("save")) {
                        try {

                            logger.info("Коллекция сохранена");
                        } catch (Exception e) {
                            logger.error("Ошибка сохранения");
                        }
                    }
                }
            } catch (Exception e) {
                logger.info("Консольный поток завершён");
            }
        }).start();

        while (true) {
            selector.select();

            Iterator<SelectionKey> keys = selector.selectedKeys().iterator();

            while (keys.hasNext()) {
                SelectionKey key = keys.next();
                keys.remove();


                if (key.isAcceptable()) {
                    SocketChannel client = server.accept();
                    client.configureBlocking(false);
                    client.register(selector, SelectionKey.OP_READ);

                    logger.debug("Новое подключение");
                }


                else if (key.isReadable()) {
                        key.interestOps(0);

                        SocketChannel client = (SocketChannel) key.channel();

                    readPool.submit(() -> {
                        try {
                            ByteBuffer sizeBuffer = ByteBuffer.allocate(4);

                            while (sizeBuffer.hasRemaining()) {
                                int bytesRead = client.read(sizeBuffer);

                                if (bytesRead == -1) {
                                    client.close();
                                    return;
                                }
                            }

                            sizeBuffer.flip();
                            int size = sizeBuffer.getInt();

                            if (size <= 0 || size > 1_000_000) {
                                client.close();
                                return;
                            }

                            ByteBuffer dataBuffer = ByteBuffer.allocate(size);

                            while (dataBuffer.hasRemaining()) {
                                int bytesRead = client.read(dataBuffer);

                                if (bytesRead == -1) {
                                    client.close();
                                    return;
                                }
                            }

                            ObjectInputStream ois = new ObjectInputStream(
                                    new ByteArrayInputStream(dataBuffer.array())
                            );

                            Request request = (Request) ois.readObject();

                            workerPool.submit(() -> {

                                String result;

                                String login = request.getLogin();
                                String password = request.getPassword();
                                String cmd = request.getCommandName();

                                if (cmd.equals("register")) {

                                    if (login == null || login.isBlank() || password == null || password.isBlank()) {
                                        result = "Логин и пароль не могут быть пустыми";
                                    } else {
                                        if (db.register(login, password)) {
                                            result = "Регистрация успешна";
                                        } else {
                                            result = "Пользователь уже существует";
                                        }
                                    }

                                } else {

                                    if (!db.login(login, password)) {
                                        result = "Неверный логин или пароль";
                                    } else {
                                        result = cmm.execute(request);
                                    }
                                }
                                final String finalResult = result;
                                new Thread(() -> {
                                    try {
                                        Response response = new Response(finalResult);

                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        ObjectOutputStream oos = new ObjectOutputStream(baos);
                                        oos.writeObject(response);

                                        byte[] respBytes = baos.toByteArray();

                                        ByteBuffer out = ByteBuffer.allocate(4 + respBytes.length);
                                        out.putInt(respBytes.length);
                                        out.put(respBytes);
                                        out.flip();

                                        while (out.hasRemaining()) {
                                            client.write(out);
                                        }

                                        client.close();

                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }).start();

                            });

                        } catch (ClosedChannelException e) {
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                }
            }
        }
    }
}
