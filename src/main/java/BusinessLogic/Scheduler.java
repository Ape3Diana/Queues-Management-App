package BusinessLogic;

import Model.*;

import java.util.ArrayList;
import java.util.List;

public class Scheduler {
    private List<Server> servers;
    private int maxNoServers;
    private int maxTasksPerServer;
    private Strategy strategy;

    public Scheduler(int maxNoServers, int maxTasksPerServer, SelectionPolicy selectionPolicy) {
        this.maxNoServers = maxNoServers;
        this.maxTasksPerServer = maxTasksPerServer;
        this.servers = new ArrayList<>();

        for (int i = 0; i < maxNoServers; i++) {
            Server server = new Server();
            servers.add(server);

            Thread serverThread = new Thread(server);
            serverThread.start();
        }

        changeStrategy(selectionPolicy);
    }

    public List<Server> getServers(){
        return servers;
    }

    public void changeStrategy(SelectionPolicy policy){
        if(policy == SelectionPolicy.SHORTEST_QUEUE)
            strategy=new ConcreteStrategyQueue();
        if(policy==SelectionPolicy.SHORTEST_TIME)
            strategy=new ConcreteStrategyTime();
    }

    public void dispatchTask(Task t){
        if (strategy != null)
            strategy.addTask(servers, t, maxTasksPerServer);
    }


}
