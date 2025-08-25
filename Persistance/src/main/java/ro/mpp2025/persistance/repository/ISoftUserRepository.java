package ro.mpp2025.persistance.repository;

import ro.mpp2025.domain.SoftUser;

public interface ISoftUserRepository extends IRepository<Long, SoftUser> {

    SoftUser findByUsernameAndPassword(String username, String password);

}
