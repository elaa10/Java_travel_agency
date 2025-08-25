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
import java.net.Socket;
import java.net.SocketException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;


public class ServicesRpcProxy implements IService {
    private final String host;
    private final int port;

    private static final Logger logger = LogManager.getLogger();

    private IObserver softUserObserver;

    private ObjectInputStream input;
    private ObjectOutputStream output;
    private Socket connection;

    private final BlockingQueue<Response> qresponses;
    private volatile boolean finished;

    public ServicesRpcProxy(String host, int port) {
        logger.info("Creating proxy");
        this.host = host;
        this.port = port;
        qresponses=new LinkedBlockingQueue<Response>();
    }

    private void initializeConnection() throws MyException {
        try {
            connection=new Socket(host,port);
            output=new ObjectOutputStream(connection.getOutputStream());
            output.flush();
            input=new ObjectInputStream(connection.getInputStream());
            finished=false;
            startReader();
            logger.info("Connection initialized");
        } catch (IOException e) {
            logger.error("Error connecting to server " + e);
            throw new MyException("Error connecting to server " + e);
        }
    }

    private void closeConnection() {
        finished=true;
        try {
            input.close();
            output.close();
            connection.close();
            softUserObserver=null;
            logger.info("Closed connection");
        } catch (IOException e) {
            logger.error("Error closing connection: " + e);
        }
    }

    private void sendRequest(Request request)throws MyException {
        try {
            output.writeObject(request);
            output.flush();
            logger.info("Request sent: " + request);
        } catch (IOException e) {
            logger.error("Error sending object " + e);
            throw new MyException("Error sending object " + e);
        }
    }

    private Response readResponse() throws MyException {
        Response response = null;
        try{
            response=qresponses.take();
            logger.info("Response received: " + response);
        } catch (InterruptedException e) {
            logger.error("Reading response error " + e);
            throw new MyException("Reading response error " + e);
        }
        return response;
    }

    private void startReader(){
        Thread tw=new Thread(new ReaderThread());
        tw.start();
    }



    private void handleUpdate(Response response) {
        if (response.type() == ResponseType.RESERVATION_MADE) {
            Reservation reservation = (Reservation) response.data();
            logger.info("Reservation made " + reservation);
            try {
                softUserObserver.reservationMade(reservation);
            } catch (MyException e) {
                logger.error("Error handle update: " + e);
            }
        }
    }

    private boolean isUpdate(Response response) {
        return response.type() == ResponseType.RESERVATION_MADE;
    }

    @Override
    public SoftUser login(SoftUser softUser, IObserver softUserObserver) throws MyException {
        initializeConnection();
        sendRequest(new Request.Builder().type(RequestType.LOGIN)
                .data(softUser).build());
        Response response = readResponse();

        if (response.type() == ResponseType.OK) {
            this.softUserObserver = softUserObserver;
            logger.info("Logged in");
            return (SoftUser) response.data();
        }

        if (response.type() == ResponseType.ERROR) {
            logger.error("Error logging in" + response.data().toString());
            String err = response.data().toString();
            closeConnection();
            throw new MyException(err);
        }
        return null;
    }

    public void logout(SoftUser softUser, IObserver client) throws MyException {
        Request req = new Request.Builder().type(RequestType.LOGOUT).data(softUser).build();
        sendRequest(req);
        Response response = readResponse();
        closeConnection();
        if (response.type() == ResponseType.ERROR) {
            logger.error("Error logging out" + response.data().toString());
            String err = response.data().toString();
            throw new MyException(err);
        } else {
            logger.info("Logged out");
        }
    }

    @Override
    public Iterable<Trip> getAllTrips() throws MyException {
        sendRequest(new Request.Builder().type(RequestType.GET_ALL_TRIPS).data(null).build());
        Response response = readResponse();

        if (response.type() == ResponseType.ERROR) {
            logger.error("Error getting trips" + response.data().toString());
            String err = response.data().toString();
            throw new MyException(err);
        }else {
            logger.info("Got trips");
        }
        return (List<Trip>) response.data();
    }

    @Override
    public Iterable<Trip> searchTripsByObjectiveAndTime(String objective, LocalDate date, int startHour, int endHour) throws MyException {
        String[] data = new String[]{objective, date.toString(), String.valueOf(startHour), String.valueOf(endHour)};
        sendRequest(new Request.Builder().type(RequestType.GET_ALL_TRIPS_BY_DATE).data(data).build());

        Response response = readResponse();

        if (response.type() == ResponseType.ERROR) {
            logger.error("Error getting artists" + response.data().toString());
            String err = response.data().toString();
            throw new MyException(err);
        } else {
            logger.info("Got trips");
        }
        return (List<Trip>) response.data();
    }

    @Override
    public Trip getTripById(Long id) throws MyException {
        sendRequest(new Request.Builder().type(RequestType.FIND_TRIP).data(id).build());
        Response response = readResponse();

        if (response.type() == ResponseType.ERROR) {
            logger.error("Error finding trip" + response.data().toString());
            String err = response.data().toString();
            throw new MyException(err);
        } else {
            logger.info("Found trip");
        }
        return (Trip) response.data();
    }


    @Override
    public void makeReservation(String clientName, String clientPhone, int ticketCount, Trip trip) throws MyException {
        Object[] data = new Object[]{clientName, clientPhone, ticketCount, trip};
        sendRequest(new Request.Builder().type(RequestType.MAKE_RESERVATION).data(data).build());

        Response response = readResponse();
        if (response.type() == ResponseType.ERROR) {
            logger.error("Error making reservation" + response.data().toString());
            String err = response.data().toString();
            throw new MyException(err);
        }else {
            logger.info("Reservation made");
        }
    }

    private class ReaderThread implements Runnable{
        public void run() {
            while(!finished){
                try {
                    Object response=input.readObject();
                    logger.info("response received " + response);
                    if (isUpdate((Response)response)){
                        handleUpdate((Response)response);
                    }else{
                        try {
                            qresponses.put((Response)response);
                        } catch (InterruptedException e) {
                            logger.error("Queue putting response error: " + e);
                        }
                    }
                } catch (IOException|ClassNotFoundException e) {
                    if (e instanceof SocketException)
                        logger.info("Socket closed: " + e);
                    else
                        logger.error("Reading error: " + e);
                }
            }
        }
    }

}
