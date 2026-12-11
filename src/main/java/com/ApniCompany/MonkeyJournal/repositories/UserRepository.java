    package com.ApniCompany.MonkeyJournal.repositories;

    import com.ApniCompany.MonkeyJournal.models.User;
    import org.bson.types.ObjectId;
    import org.springframework.data.mongodb.repository.MongoRepository;
    import org.springframework.stereotype.Repository;

    @Repository
    public interface UserRepository extends MongoRepository<User, ObjectId> {
        User findByUsername(String username);

        User findUserById(ObjectId id);
    }
