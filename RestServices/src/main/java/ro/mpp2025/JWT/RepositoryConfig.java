package ro.mpp2025.JWT;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ro.mpp2025.persistance.repository.ISoftUserRepository;
import ro.mpp2025.persistance.repository.jdbc.SoftUserDBRepository;

import java.util.Properties;

@Configuration
public class RepositoryConfig {

    private final Properties props;

    public RepositoryConfig(Properties props) {
        this.props = props;
    }

    @Bean
    public ISoftUserRepository userRepository() {
        return new SoftUserDBRepository(props);
    }
}
