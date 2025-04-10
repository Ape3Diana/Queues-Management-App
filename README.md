# QUEUES MANAGEMENT APPLICATION USING THREADS AND SYNCHRONIZATION MECHANISMS

This application simulates a queue-based client-service system with the main goal of minimizing client waiting time. It models real-world service scenarios where multiple clients arrive over time and are assigned to queues (each queue representing a server or service point).

The simulation runs over a configurable time interval and begins by generating a number of clients, each with a unique ID, a randomly generated arrival time, and a service time within a given range. These values are all configurable via the graphical user interface before the simulation starts. Once the simulation begins, clients are introduced into the system according to their arrival time.

Each queue is managed by its own thread and acts as a server that processes tasks (clients) in a first-come, first-served manner. The simulation continuously updates the queue states and logs the current state of waiting clients, each queue’s content, and other performance metrics such as average waiting time and peak hour (the moment in the simulation with the highest total queue load).

At the end of the simulation, the application provides a summary including the calculated average waiting time of the clients and the time unit during which the system experienced the highest demand (peak hour). All relevant logs are written to a file called "simulationLog.txt", and the real-time state is also displayed in a GUI panel.