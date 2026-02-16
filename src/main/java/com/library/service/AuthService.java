package com.library.service;

import java.util.List;
import java.util.Optional;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.library.model.User;
import com.library.repository.UserRepository;

@Service
@Transactional
public class AuthService {
    
    private final UserRepository userRepository;
    
    @Autowired
    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    public Optional<User> authenticate(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            if (!user.getIsActive()) {
                return Optional.empty();
            }
            
            if (BCrypt.checkpw(password, user.getPassword())) {
                return Optional.of(user);
            }
        }
        
        return Optional.empty();
    }
    
    public Optional<User> registerUser(String username, String password, String fullName, 
                                      String email, String phone, User.Role role) {
        if (userRepository.existsByUsername(username)) {
            return Optional.empty();
        }
        
        if (userRepository.existsByEmail(email)) {
            return Optional.empty();
        }
        
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        
        User newUser = new User(username, hashedPassword, fullName, email, role);
        newUser.setPhone(phone);
        
        User savedUser = userRepository.save(newUser);
        
        return Optional.of(savedUser);
    }
    
    public boolean changePassword(Long userId, String currentPassword, String newPassword) {
        Optional<User> userOpt = userRepository.findById(userId);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            if (BCrypt.checkpw(currentPassword, user.getPassword())) {
                String hashedNewPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
                user.setPassword(hashedNewPassword);
                
                userRepository.save(user);
                return true;
            }
        }
        
        return false;
    }
    
    public boolean resetPassword(Long userId, String newPassword) {
        Optional<User> userOpt = userRepository.findById(userId);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            String hashedNewPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
            user.setPassword(hashedNewPassword);
            
            userRepository.save(user);
            return true;
        }
        
        return false;
    }
    
    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }
    
    @Transactional(readOnly = true)
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public Optional<User> updateUserProfile(Long userId, String fullName, String email, String phone) {
        Optional<User> userOpt = userRepository.findById(userId);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
                return Optional.empty();
            }
            
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);
            
            User updatedUser = userRepository.save(user);
            return Optional.of(updatedUser);
        }
        
        return Optional.empty();
    }
    
    public boolean activateUser(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setIsActive(true);
            userRepository.save(user);
            return true;
        }
        
        return false;
    }
    
    public boolean deactivateUser(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setIsActive(false);
            userRepository.save(user);
            return true;
        }
        
        return false;
    }
    
    public boolean changeUserRole(Long userId, User.Role newRole) {
        Optional<User> userOpt = userRepository.findById(userId);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setRole(newRole);
            userRepository.save(user);
            return true;
        }
        
        return false;
    }
    
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public List<User> getUsersByRole(User.Role role) {
        return userRepository.findByRole(role);
    }
    
    @Transactional(readOnly = true)
    public List<User> getActiveUsers() {
        return userRepository.findByIsActive(true);
    }
    
    @Transactional(readOnly = true)
    public List<User> getInactiveUsers() {
        return userRepository.findByIsActive(false);
    }
    
    @Transactional(readOnly = true)
    public List<User> searchUsers(String username, String fullName, String email, 
                                 User.Role role, Boolean isActive) {
        return userRepository.findUsersWithMultipleCriteria(username, fullName, email, role, isActive);
    }
    
    public boolean deleteUser(Long userId) {
        if (userRepository.existsById(userId)) {
            userRepository.deleteById(userId);
            return true;
        }
        return false;
    }
    
    @Transactional(readOnly = true)
    public long countTotalUsers() {
        return userRepository.count();
    }
    
    @Transactional(readOnly = true)
    public long countUsersByRole(User.Role role) {
        return userRepository.countByRole(role);
    }
    
    @Transactional(readOnly = true)
    public long countActiveUsers() {
        return userRepository.countByIsActiveTrue();
    }
    
    @Transactional(readOnly = true)
    public long countInactiveUsers() {
        return userRepository.countByIsActiveFalse();
    }
}
