package Model;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Server implements Runnable {
    private BlockingQueue<Task> tasks;
    private AtomicInteger waitingPeriod;
    private AtomicInteger clientsServed;
    private AtomicInteger timeClientsServed;
    private AtomicInteger timeWaiting;
    private AtomicInteger clientsWaiting;
    private AtomicInteger firstClientID;

    public Task[] getTasks(){
        return tasks.toArray(new Task[0]);
    }

    public AtomicInteger getWaitingPeriod() {
        return waitingPeriod;
    }

    public AtomicInteger getTimeClientsServed() {
        return timeClientsServed;
    }

    public AtomicInteger getTimeWaiting() {
        return timeWaiting;
    }

    public AtomicInteger getClientsWaiting() {
        return clientsWaiting;
    }

    public AtomicInteger getFirstClientID() {
        return firstClientID;
    }

    public AtomicInteger getClientsServed() {
        return clientsServed;
    }

    public Server(){
        tasks = new LinkedBlockingQueue<>();
        waitingPeriod = new AtomicInteger(0);
        clientsServed = new AtomicInteger(0);
        timeClientsServed = new AtomicInteger(0);
        timeWaiting = new AtomicInteger(0);
        clientsWaiting = new AtomicInteger(0);
        firstClientID = new AtomicInteger(0);
    }

    public void addTask(Task newTask) {
        if(tasks.size() == 0)
            firstClientID.set(0);
        tasks.add(newTask);
        waitingPeriod.addAndGet(newTask.getServiceTime());
    }

    @Override
    public void run() {
        while (true) {
            try {
                Task currentTask = tasks.peek();
                if(currentTask!=null){
                    timeWaiting.addAndGet(tasks.size()-1);

                    if(firstClientID.get() != currentTask.getID()){
                        clientsServed.incrementAndGet();
                        firstClientID.set(currentTask.getID());
                    }

                    if(currentTask.getServiceTime() == 1){
                        tasks.poll();
                        timeClientsServed.incrementAndGet();
                        if (tasks.peek()!=null) clientsWaiting.incrementAndGet();
                    }
                    else
                        currentTask.setServiceTime(currentTask.getServiceTime() - 1);

                    waitingPeriod.addAndGet(-1);

                }

                Thread.sleep(1000);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void printQueueState(StringBuilder logMessage) {
        for (Task task : this.getTasks()) {
            logMessage.append("(").append(task.getID())
                    .append(", ").append(task.getArrivalTime()).append(", ").append(task.getServiceTime()).append(") ");
        }

        logMessage.append("] | Total Waiting Time: ").append(waitingPeriod.get()).append("s");
        logMessage.append("\n");
    }

}
