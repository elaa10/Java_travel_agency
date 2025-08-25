import ro.mpp2025.domain.Reservation;
import ro.mpp2025.domain.SoftUser;
import ro.mpp2025.domain.Trip;
import ro.mpp2025.network.utils.AbstractServer;
import ro.mpp2025.network.utils.RpcConcurrentServer;
import ro.mpp2025.network.utils.ServerException;
import ro.mpp2025.persistance.repository.IReservationRepository;
import ro.mpp2025.persistance.repository.ISoftUserRepository;
import ro.mpp2025.persistance.repository.ITripRepository;
import ro.mpp2025.persistance.repository.jdbc.ReservationDBRepository;
import ro.mpp2025.persistance.repository.jdbc.SoftUserDBRepository;
import ro.mpp2025.persistance.repository.jdbc.TripDBRepository;
import ro.mpp2025.server.ServicesImpl;
import ro.mpp2025.services.IService;

import java.io.IOException;
import java.util.Properties;

public class StartRpcServer {
    private static int defaultPort = 55555;

    public static void main(String[] args) {
        // UserRepository userRepo=new UserRepositoryMock();
        Properties serverProps=new Properties();
        try {
            serverProps.load(StartRpcServer.class.getResourceAsStream("/server.properties"));
            System.out.println("Server properties set. ");
            serverProps.list(System.out);
        } catch (IOException e) {
            System.err.println("Cannot find server.properties "+e);
            return;
        }

        ISoftUserRepository softUserRepo = new SoftUserDBRepository(serverProps);
        ITripRepository tripRepo = new TripDBRepository(serverProps);
        IReservationRepository reservationRepo = new ReservationDBRepository(serverProps, tripRepo);
        IService service = new ServicesImpl(softUserRepo, tripRepo, reservationRepo);

        int chatServerPort=defaultPort;

        try {
            chatServerPort = Integer.parseInt(serverProps.getProperty("server.port"));
        }
        catch (NumberFormatException nef){
            System.err.println("Wrong  Port Number"+nef.getMessage());
            System.err.println("Using default port "+defaultPort);
        }

        System.out.println("Starting server on port: "+chatServerPort);
        AbstractServer server = new RpcConcurrentServer(chatServerPort, service);
        try {
            server.start();
        } catch (ServerException e) {
            System.err.println("Error starting the server" + e.getMessage());
        }finally {
            try {
                server.stop();
            }catch(ServerException e){
                System.err.println("Error stopping server "+e.getMessage());
            }
        }
    }
}
