package com.chascone.cafe.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.chascone.cafe.model.AlertaStock;

@Repository
public interface AlertaStockRepository extends JpaRepository<AlertaStock, Long> {

    List<AlertaStock> findAllByOrderByIdDesc();

    boolean existsByProductoIdAndEstado(Long productoId, String estado);
}
