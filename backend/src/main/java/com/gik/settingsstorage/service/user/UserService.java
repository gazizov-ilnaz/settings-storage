package com.gik.settingsstorage.service.user;

import com.gik.settingsstorage.controller.dto.UserDto;
import com.gik.settingsstorage.controller.dto.UserUpdateDto;
import com.gik.settingsstorage.entity.User;

import java.util.List;

public interface UserService {
     List<UserDto> getUsers();

     User getById(int id);

     User getByName(String name);

     void saveUser(User user);

     User updateUser(UserUpdateDto data);

     void deleteUser(int id);
}
