package org.test1.route_lms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.test1.route_lms.model.Tag;

import java.util.Optional;

@Repository
public interface TagRepo extends JpaRepository<Tag,Long> {
     boolean existsByName(String name);
     Optional<Tag> findByName(String name);
}
