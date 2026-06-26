/**
 *
 * Copyright (c) 2020.  3rd Eye. All Rights Reserved.
 */
package com.thirdeye.vehicle.api.service.impl;

import java.util.Optional;
import javax.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.thirdeye.vehicle.api.entity.User;
import com.thirdeye.vehicle.api.repository.UserRepository;
import com.thirdeye.vehicle.api.service.UserService;

@Service
@Transactional
public class UserServiceImpl implements UserService {

	@Autowired
    UserRepository userRepo;

	@Override
	public Optional<User> getUserById( Long id)
	{
		return userRepo.findById(id);
	}

}
