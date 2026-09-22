package com.gik.settingsstorage.service.user;

import com.gik.settingsstorage.controller.dto.UserDto;
import com.gik.settingsstorage.controller.dto.UserUpdateDto;
import com.gik.settingsstorage.entity.User;

import java.util.List;

public interface UserService {
     UserDto getCurrentUser();

     List<UserDto> getUsers();

     UserDto getUserDtoById(int id);

     UserDto getUserDtoByName(String name);

     User getUserById(int id);

     User getUserByName(String name);

     void saveUser(User user);

     void updateUser(UserUpdateDto data);

     void deleteUser(int id);
}
