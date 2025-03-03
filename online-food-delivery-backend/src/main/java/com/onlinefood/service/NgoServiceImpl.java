package com.onlinefood.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.onlinefood.dao.NgoDao;
import com.onlinefood.entity.Ngo;

@Service
public class NgoServiceImpl implements NgoService {

	@Autowired
	private NgoDao ngoDao;

	@Override
	public Ngo addNgo(Ngo ngo) {
		// TODO Auto-generated method stub
		return ngoDao.save(ngo);
	}

	@Override
	public Ngo getById(int ngoId) {
		// TODO Auto-generated method stub
		return ngoDao.findById(ngoId).orElse(null);
	}

	@Override
	public List<Ngo> getByStatus(String status) {
		// TODO Auto-generated method stub
		return ngoDao.findByStatus(status);
	}

}
