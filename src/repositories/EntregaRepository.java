package repositories;

import entities.Entrega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EntregaRepository extends JpaRepository<Entrega, Integer>, JpaSpecificationExecutor<Entrega> {
    boolean existsByMotorista_Id(Integer id);

    boolean existsByVeiculo_Id(Integer id);
}