package org.com.camerquiz.repositories;

import org.com.camerquiz.entities.Response;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResponseRepository extends JpaRepository<Response, Long> {
}
