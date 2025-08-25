package ro.mpp2025.network.rpcprotocol;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.domain.Reservation;
import ro.mpp2025.domain.SoftUser;
import ro.mpp2025.domain.Trip;
import ro.mpp2025.services.IObserver;
import ro.mpp2025.services.IService;
import ro.mpp2025.services.MyException;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.Socket;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


public class ClientRpcReflectionWorker implements Runnable, IObserver {
    private final IService service;
    private final Socket connection;


    private ObjectInputStream input;
    private ObjectOutputStream output;
    private volatile boolean connected;

    private static Logger logger = LogManager.getLogger();

    public ClientRpcReflectionWorker(IService service, Socket connection) {
        logger.info("Creating worker");
        this.service = service;
        this.connection = connection;
        try{
            output=new ObjectOutputStream(connection.getOutputStream());
            output.flush();
            input=new ObjectInputStream(connection.getInputStream());
            connected=true;
            logger.info("Worker created");
        } catch (IOException e) {
            logger.error(e);
        }
    }

    public void run() {
        while(connected){
            try {
                Object request=input.readObject();
                Response response=handleRequest((Request)request);
                if (response!=null){
                    sendResponse(response);
                }
            } catch (IOException|ClassNotFoundException e) {
                logger.error("Error in worker (reading): "+e);
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                logger.error("Error in worker (sleeping): "+e);
            }
        }
        try {
            input.close();
            output.close();
            connection.close();
        } catch (IOException e) {
            logger.error("Error in worker (closing connection): "+e);
        }
    }

    private static final Response okResponse=new Response.Builder().type(ResponseType.OK).build();

    private Response handleRequest(Request request){
        Response response=null;
        String handlerName="handle"+(request).type();
        logger.traceEntry("method entered: "+handlerName+" with parameters "+request);
        try {
            Method method=this.getClass().getDeclaredMethod(handlerName, Request.class);
            response=(Response)method.invoke(this,request);
            logger.info("Method invoked: "+handlerName+" with response "+response);
        } catch (NoSuchMethodException|InvocationTargetException|IllegalAccessException e) {
            e.printStackTrace();
            logger.error("Error in worker (invoking method handleRequest): "+e);
        }

        return response;
    }

    private Response handleLOGIN(Request request) {
        logger.traceEntry("method entered: handleLOGIN with parameters " + request);
        SoftUser softUser = (SoftUser) request.data();
        try {
            SoftUser foundSoftUser = service.login(softUser, this);
            logger.info("Employee logged in");
            return new Response.Builder().type(ResponseType.OK).data(foundSoftUser).build();
        } catch (MyException e) {
            connected = false;
            logger.error("Error in worker (solving method handleLOGIN): " + e);
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }

    private Response handleLOGOUT(Request request){
        logger.traceEntry("method entered: handleLOGOUT with parameters "+request);
        SoftUser softUser=(SoftUser) request.data();
        try {
            service.logout(softUser, this);
            connected=false;
            logger.info("User logged out");
            return okResponse;
        } catch (MyException e) {
            logger.error("Error in worker (solving method handleLOGOUT): "+e);
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }

    private Response handleMAKE_RESERVATION(Request request) {
        logger.traceEntry("method entered: handleMAKE_RESERVATION with parameters " + request);
        Object[] data = (Object[]) request.data();
        String clientName = (String) data[0];
        String clientPhone = (String) data[1];
        int ticketCount = (int) data[2];
        Trip trip = (Trip) data[3];

        try {
            service.makeReservation(clientName, clientPhone, ticketCount, trip);
            logger.info("Reservation successful for " + clientName + ", " + ticketCount + " tickets");
            return new Response.Builder().type(ResponseType.OK).build();
        } catch (MyException e) {
            logger.error("Error in worker (solving method handleMAKE_RESERVATION): " + e);
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }



    private Response handleGET_ALL_TRIPS(Request request){
        logger.traceEntry("method entered: handleGET_ALL_TRIPS with parameters " + request);
        try {
            List<Trip> trips = (List<Trip>) service.getAllTrips();
            logger.info("Trips found: " + trips);
            return new Response.Builder().type(ResponseType.GET_ALL_TRIPS).data(trips).build();
        } catch (MyException e) {
            logger.error("Error in worker (solving method handleGET_ALL_TRIPS): " + e);
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }


    private Response handleGET_ALL_TRIPS_BY_DATE(Request request) {
        logger.traceEntry("method entered: handleGET_ALL_TRIPS_BY_DATE with parameters " + request);
        String[] requestData = (String[]) request.data(); // Presupunem că datele sunt trimise ca un array de Stringuri
        String objective = requestData[0];
        LocalDate date = LocalDate.parse(requestData[1]);
        int startHour = Integer.parseInt(requestData[2]);
        int endHour = Integer.parseInt(requestData[3]);

        try {
            List<Trip> trips = (List<Trip>) service.searchTripsByObjectiveAndTime(objective, date, startHour, endHour);
            logger.info("Trips found: " + trips);
            return new Response.Builder().type(ResponseType.GET_ALL_TRIPS_BY_DATE).data(trips).build();
        } catch (MyException e) {
            logger.error("Error in worker (solving method handleGET_ALL_TRIPS_BY_DATE): " + e);
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }

    private Response handleFIND_TRIP(Request request) {
        logger.traceEntry("method entered: handleFIND_TRIP with parameters " + request);
        Long tripId = (Long) request.data();

        try {
            Trip trip = service.getTripById(tripId);
            logger.info("Trip found: " + trip);
            return new Response.Builder().type(ResponseType.FIND_TRIP).data(trip).build();
        } catch (MyException e) {
            logger.error("Error in worker (solving method handleFIND_TRIP): " + e);
            return new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
    }


    private void sendResponse(Response response) throws IOException{
        logger.traceEntry("method entered: sendResponse with parameters "+response);
        output.writeObject(response);
        output.flush();
        logger.info("Response sent");
    }

    @Override
    public void reservationMade(Reservation reservation) throws MyException {
        Response resp=new Response.Builder().type(ResponseType.RESERVATION_MADE).data(reservation).build();
        logger.info("Reservation made "+reservation);
        try {
            sendResponse(resp);
            logger.info("Response sent");
        } catch (IOException e) {
            e.printStackTrace();
            logger.error("Error in worker (sending response): "+e);
        }
    }
}
