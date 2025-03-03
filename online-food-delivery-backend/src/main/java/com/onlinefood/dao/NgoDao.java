package com.onlinefood.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.onlinefood.entity.Ngo;

@Repository
public interface NgoDao extends JpaRepository<Ngo, Integer> {

	List<Ngo> findByStatus(String status);

}
