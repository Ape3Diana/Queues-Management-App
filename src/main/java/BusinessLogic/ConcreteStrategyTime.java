package BusinessLogic;

import Model.*;

import java.util.List;

public class ConcreteStrategyTime implements Strategy {

    @Override
    public void addTask(List<Server> servers, Task t, int maxTasksPerServer) {
        Server selectedServer = null;
        int minWaitingTime = Integer.MAX_VALUE;

        for (Server server : servers) {
            int currentWaitingTime = server.getWaitingPeriod().get();

            if (currentWaitingTime < minWaitingTime && server.getTasks().length < maxTasksPerServer) {
                minWaitingTime = currentWaitingTime;
                selectedServer = server;
            }
        }

        if (selectedServer != null)
            selectedServer.addTask(t);
    }
}
