package ro.mpp2025.network.utils;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.network.rpcprotocol.ClientRpcReflectionWorker;
import ro.mpp2025.services.IService;

import java.net.Socket;


public class RpcConcurrentServer extends AbsConcurrentServer {
    private final IService service;
    private static final Logger logger = LogManager.getLogger();

    public RpcConcurrentServer(int port, IService service) {
        super(port);
        this.service = service;
        logger.info("Chat- ChatRpcConcurrentServer");
    }

    @Override
    protected Thread createWorker(Socket client) {
        ClientRpcReflectionWorker worker=new ClientRpcReflectionWorker(service, client);
        Thread tw = new Thread(worker);
        return tw;
    }

    @Override
    public void stop(){
        logger.info("Stopping services ...");
    }
}
