package org.com.camerquiz.repositories;

import org.com.camerquiz.entities.Party;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartyRepository extends JpaRepository<Party, String> {
}
