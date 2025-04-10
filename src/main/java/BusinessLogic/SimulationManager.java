package BusinessLogic;

import GUI.*;
import Model.*;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SimulationManager implements Runnable {
    public int timeLimit;
    public int maxProcessingTime;
    public int minProcessingTime;
    public int numberOfServers;
    public int numberOfClients;
    public SelectionPolicy selectionPolicy;

    private Scheduler scheduler;
    private SimulationFrame frame;
    private SimulationDisplayFrame displayFrame;
    private List<Task> generatedTasks;
    private BufferedWriter fileWriter;

    private int peakHour = 0;
    private int peakHourClientsNumber = 0;
    private int totalClientsWaiting = 0;
    private int totalTimeWaiting = 0;
    private int totalServiceTime=0;
    private int totalClientsServed = 0;

    public SimulationManager(OptionsFrame optionsFrame) {
        timeLimit = optionsFrame.getSimTime();
        numberOfServers = optionsFrame.getNumServers();
        numberOfClients = optionsFrame.getNumClients();
        minProcessingTime = optionsFrame.getMinServiceTime();
        maxProcessingTime = optionsFrame.getMaxServiceTime();
        selectionPolicy = (optionsFrame.getSelectionPolicy().equals("SHORTEST_TIME") ? SelectionPolicy.SHORTEST_TIME : SelectionPolicy.SHORTEST_QUEUE);

        this.scheduler = new Scheduler(numberOfServers, optionsFrame.getMaxClientsPerServer(), selectionPolicy);
        this.generatedTasks = new ArrayList<>();
        generateNRandomTasks(optionsFrame.getMinArrivalTime(), optionsFrame.getMaxArrivalTime());

        frame= new SimulationFrame();
        displayFrame = new SimulationDisplayFrame(scheduler.getServers());
        displayFrame.setVisible(true);

        try {
            File file = new File("simulationLog.txt");
            //File file = new File("Test3Time.txt");
            //File file = new File("Test3Queue.txt");
            if (!file.exists())
                file.createNewFile();
            fileWriter = new BufferedWriter(new FileWriter(file, false));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void generateNRandomTasks(int minArrivalTime, int maxArrivalTime) {
        generatedTasks = new ArrayList<>();
        Random random = new Random();

        for (int i = 0; i < numberOfClients; i++) {
            int arrivalTime = minArrivalTime + random.nextInt(maxArrivalTime - minArrivalTime + 1);
            int processingTime = minProcessingTime + random.nextInt(maxProcessingTime - minProcessingTime + 1);

            Task newTask = new Task(i + 1, arrivalTime, processingTime);
            generatedTasks.add(newTask);
        }

        generatedTasks.sort(new ArrivalTimeComparator());
    }

    public void processTask(int currentTime){
        for (Task task : new ArrayList<>(generatedTasks))
            if (task.getArrivalTime() == currentTime) {
                scheduler.dispatchTask(task);
                generatedTasks.remove(task);
            }
    }

    public void appendClientsToLog(StringBuilder logMessage) {
        logMessage.append("Waiting clients: ");
        for (Task task : generatedTasks)
            logMessage.append("(").append(task.getID()).append(",").append(task.getArrivalTime()).append(",").append(task.getServiceTime()).append(") ");
        logMessage.append("\n");
    }

    public void appendServersToLog(StringBuilder logMessage) {
        int i=1;
        for(Server server: scheduler.getServers()){
            logMessage.append("Queue ").append(i).append(": [");
            server.printQueueState(logMessage);
            logMessage.append("     Total waiting time: ").append(server.getTimeWaiting().get()).append("\n");
            logMessage.append("     Waiting clients number: ").append(server.getClientsWaiting().get()).append("\n");
            logMessage.append("     Total service time: ").append(server.getTimeClientsServed().get()).append("\n");
            logMessage.append("     Served clients number: ").append(server.getClientsServed().get()).append("\n");
            i++;
        }
    }

    public void writeLogInFile(StringBuilder logMessage) {
        try {
            fileWriter.write(logMessage.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean waitingQueueIsNotEmpty(){
        return !generatedTasks.isEmpty();
    }

    public boolean serversAreNotEmpty(){
        if(generatedTasks.size() != numberOfClients) {
            boolean allServersEmpty = true;
            for(Server server: scheduler.getServers())
                if(server.getTasks().length > 0) allServersEmpty = false;
            return !allServersEmpty;
        }
        return true;
    }

    public void updateWaitingTime(int currentTime){
        for(Server server: scheduler.getServers()) {
            for(int j=0;j<server.getTasks().length;j++) {
                //a new client is waiting
                if (j!=0 && server.getTasks()[j].getArrivalTime() == currentTime - 1)
                    server.getClientsWaiting().getAndAdd(1);
            }
        }
    }

    public void checkPeakHour(int currentTime){
        int clientsNumber=0;
        for(Server server: scheduler.getServers())
            clientsNumber += server.getTasks().length;
        if(clientsNumber > peakHourClientsNumber) {
            peakHourClientsNumber=clientsNumber;
            peakHour = currentTime;
        }
    }

    public void calcAvgWaitingTimeAndAvgServiceTime(){
        for(Server server: scheduler.getServers()) {
            totalClientsWaiting += server.getClientsWaiting().get();
            totalTimeWaiting += server.getTimeWaiting().get();

            totalServiceTime += server.getTimeClientsServed().get();
            totalClientsServed += server.getClientsServed().get();
        }
    }

    public void printResults(){
        StringBuilder logMessage = new StringBuilder();
        if (totalClientsWaiting==0)
            logMessage.append("Average waiting time: 0.0").append("\n");
        else {
            float avgTimeWaiting = (float) totalTimeWaiting / totalClientsWaiting;
            logMessage.append("Average waiting time: ").append(avgTimeWaiting).append("\n");
        }

        if(totalServiceTime==0)
            logMessage.append("Average service time: 0.0").append("\n");
        else{
            float avgServiceTime = (float)totalServiceTime/totalClientsServed;
            logMessage.append("Average service time: ").append(avgServiceTime).append("\n");
        }

        logMessage.append("Peak hour: ").append(peakHour).append(" | Clients number: ").append(peakHourClientsNumber).append("\n");
        frame.appendLog(logMessage.toString());
        writeLogInFile(logMessage);
    }

    @Override
    public void run() {
        int currentTime = 0;

        while (currentTime <= timeLimit && (waitingQueueIsNotEmpty() || (serversAreNotEmpty() || (!generatedTasks.isEmpty() && generatedTasks.getFirst().getArrivalTime()==currentTime)))) {
            StringBuilder logMessage = new StringBuilder();
            logMessage.append("Time ").append(currentTime).append("\n");

            processTask(currentTime);

            //update waiting time for each server
            updateWaitingTime(currentTime);

            appendClientsToLog(logMessage);
            appendServersToLog(logMessage);

            checkPeakHour(currentTime);

            logMessage.append("\n");
            frame.appendLog(logMessage.toString());
            writeLogInFile(logMessage);
            displayFrame.updateQueues(scheduler.getServers());

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            currentTime++;
        }

        //final data after the simulation ended
        StringBuilder logMessage = new StringBuilder();
        logMessage.append("FINAL SIMULATION STATUS\nTime ").append(currentTime).append("\n");
        appendClientsToLog(logMessage);
        appendServersToLog(logMessage);
        logMessage.append("\n");
        frame.appendLog(logMessage.toString());
        writeLogInFile(logMessage);

        //avg waiting time and service time
        calcAvgWaitingTimeAndAvgServiceTime();

        //print the results
        printResults();

        try {
            if (fileWriter != null) {
                fileWriter.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main (String[]args){
        new OptionsFrame();
    }

}