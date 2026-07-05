package Managers;
import LabWorks.*;

import java.util.ArrayDeque;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.locks.ReentrantLock;


/**
 * Класс {@code CollectionManager} управляет коллекцией объектов {@link LabWork}.
 *
 * <p>Предоставляет методы для:
 * <ul>
 *     <li>добавления и удаления элементов</li>
 *     <li>фильтрации и подсчёта</li>
 *     <li>получения информации о коллекции</li>
 *     <li>генерации уникальных идентификаторов</li>
 * </ul>
 *
 * <p>Коллекция хранится в виде {@link ArrayDeque}.</p>
 */

public class CollectionManager {
    private final ReentrantLock lock = new ReentrantLock();
    public ReentrantLock getLock() {
        return lock;
    }

    /**
     * Проверка, изменена ли коллекция.
     */
    private boolean isModified = false;
    /**
     * Имя файла, связанного с коллекцией (для сохранения/загрузки).
     */
    private String fileName;

    /**
     * Дата создания коллекции.
     */
    public final ZonedDateTime creationDate = ZonedDateTime.now();

    /**
     * Основная коллекция объектов LabWork.
     */
    private ArrayDeque<LabWork> collection = new ArrayDeque<>();




    public void setModified(boolean modified) {
        this.isModified = modified;
    }

    public boolean getModified() {
        return isModified;
    }

    public void removeByUser(String user) {
        lock.lock();
        try {
            collection.removeIf(lw -> user.equals(lw.getOwner()));
            setModified(true);
        } finally {
            lock.unlock();
        }
    }

    public ZonedDateTime getTime(){
        return creationDate;
    }
    public void add(LabWork labWork) {
        lock.lock();
        try {
            collection.add(labWork);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Удаляет элемент по его id.
     *
     * <p>Проходит по всей коллекции и формирует новую без удаляемого элемента.</p>
     *
     * @param id идентификатор элемента
     * @return сообщение о результате операции
     */
    public String removeById(long id) {
        lock.lock();
        try {
            ArrayDeque<LabWork> filler = new ArrayDeque<>();
            int n = collection.size();

            for (int i = 0; i < n; i++) {
                LabWork l = collection.getFirst();
                if (l.getId() != id) {
                    filler.add(l);
                }
                collection.removeFirst();
            }

            collection.clear();
            collection.addAll(filler);

            if (collection.size() == n) {
                return "Элемента с таким айди нет\n";
            } else {
                return "Элемент с таким айди удален\n";
            }

        } finally {
            lock.unlock();
        }
    }

    /**
     * Очищает коллекцию.
     */
    public void clear() {
        lock.lock();
        try {
            collection.clear();
        } finally {
            lock.unlock();
        }
    }

    public int size() {
        lock.lock();
        try {
            return collection.size();
        } finally {
            lock.unlock();
        }
    }

    public ArrayDeque<LabWork> getCollection() {
        lock.lock();
        try {
            return new ArrayDeque<>(collection);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Удаляет и возвращает первый элемент коллекции.
     *
     * @return первый элемент или {@code null}, если коллекция пуста
     */
    public LabWork removeHead() {
        lock.lock();
        try {
            return collection.poll();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Подсчитывает количество элементов с заданной сложностью.
     *
     * @param difficulty уровень сложности
     * @return количество элементов
     */
    public int countByDifficulty(Difficulty difficulty){
        lock.lock();
        try {
            return (int) collection.stream()
                    .filter(lw -> lw.getDifficulty() == difficulty)
                    .count();
        }finally {
            lock.unlock();
        }
    }


    public ArrayDeque<LabWork> filterInName(String arg){
        lock.lock();
        try {
            return collection.stream()
                    .filter(lw -> lw.getName() != null && lw.getName().contains(arg))
                    .sorted(java.util.Comparator.comparing(LabWork::getName))
                    .collect(java.util.stream.Collectors.toCollection(ArrayDeque::new));
        }finally{
            lock.unlock();
        }
    }


    public ArrayList<Difficulty> PFDD() {
        lock.lock();
        try {
            return collection.stream()
                    .map(LabWork::getDifficulty)
                    .filter(java.util.Objects::nonNull)
                    .sorted(java.util.Comparator.reverseOrder())
                    .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        }finally{
            lock.unlock();
        }
    }

    public void loadInitial(Collection<LabWork> data) {
        lock.lock();
        try {
            collection.clear();
            collection.addAll(data);
        } finally {
            lock.unlock();
        }
    }

}
