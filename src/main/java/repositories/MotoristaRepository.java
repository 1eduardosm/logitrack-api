package repositories;

import entities.Motorista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MotoristaRepository extends JpaRepository<Motorista, Integer>, JpaSpecificationExecutor<Motorista> {

}