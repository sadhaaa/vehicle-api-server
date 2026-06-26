/**
 *
 * Copyright (c) 2020.  3rd Eye. All Rights Reserved.
 */
package com.thirdeye.vehicle.api.service;

import java.util.Optional;
import com.thirdeye.vehicle.api.entity.User;

public interface UserService {

	Optional<User> getUserById(Long id);
}