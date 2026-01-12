package dev.hazoe.springdatarestdemo.repo;

import dev.hazoe.springdatarestdemo.model.JobPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;


@RepositoryRestResource
public interface JobRepo extends JpaRepository<JobPost, Integer> {
}
