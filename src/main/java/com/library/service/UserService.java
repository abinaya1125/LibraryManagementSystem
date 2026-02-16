package com.library.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.library.model.User;
import com.library.repository.UserRepository;

@Service
@Transactional
public class UserService {
    
    private final UserRepository userRepository;
    
    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    public Optional<User> createUser(String username, String password, String fullName, 
                                    String email, String phone, User.Role role) {
        if (userRepository.existsByUsername(username)) {
            return Optional.empty();
        }
        
        if (userRepository.existsByEmail(email)) {
            return Optional.empty();
        }
        
        User newUser = new User(username, password, fullName, email, role);
        newUser.setPhone(phone);
        
        User savedUser = userRepository.save(newUser);
        
        return Optional.of(savedUser);
    }
    
    public Optional<User> updateUser(Long userId, String fullName, String email, String phone) {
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
    
    public boolean deleteUser(Long userId) {
        if (userRepository.existsById(userId)) {
            userRepository.deleteById(userId);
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
    
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public List<User> getAllUsersSortedByName() {
        return userRepository.findAllByOrderByFullNameAsc();
    }
    
    @Transactional(readOnly = true)
    public List<User> getAllUsersSortedByCreationDate() {
        return userRepository.findAllByOrderByCreatedAtDesc();
    }
    
    @Transactional(readOnly = true)
    public List<User> getUsersByRole(User.Role role) {
        return userRepository.findByRole(role);
    }
    
    @Transactional(readOnly = true)
    public List<User> getAdminUsers() {
        return userRepository.findByRole(User.Role.ADMIN);
    }
    
    @Transactional(readOnly = true)
    public List<User> getRegularUsers() {
        return userRepository.findByRole(User.Role.USER);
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
    public List<User> getActiveUsersByRole(User.Role role) {
        return userRepository.findByRoleAndIsActive(role, true);
    }
    
    @Transactional(readOnly = true)
    public List<User> searchUsersByFullName(String fullName) {
        return userRepository.findByFullNameContainingIgnoreCase(fullName);
    }
    
    @Transactional(readOnly = true)
    public List<User> searchUsersByUsername(String username) {
        return userRepository.findByUsernameContainingIgnoreCase(username);
    }
    
    @Transactional(readOnly = true)
    public List<User> searchUsersByEmail(String email) {
        return userRepository.findByEmailContainingIgnoreCase(email);
    }
    
    @Transactional(readOnly = true)
    public List<User> searchUsersWithMultipleCriteria(String username, String fullName, String email,
                                                     User.Role role, Boolean isActive) {
        return userRepository.findUsersWithMultipleCriteria(username, fullName, email, role, isActive);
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
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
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
    public long countAdminUsers() {
        return userRepository.countByRole(User.Role.ADMIN);
    }
    
    @Transactional(readOnly = true)
    public long countRegularUsers() {
        return userRepository.countByRole(User.Role.USER);
    }
    
    @Transactional(readOnly = true)
    public long countActiveUsers() {
        return userRepository.countByIsActiveTrue();
    }
    
    @Transactional(readOnly = true)
    public long countInactiveUsers() {
        return userRepository.countByIsActiveFalse();
    }
    
    @Transactional(readOnly = true)
    public List<User> getUsersCreatedAfter(java.time.LocalDateTime date) {
        return userRepository.findUsersCreatedAfter(date);
    }
    
    @Transactional(readOnly = true)
    public long[] getDashboardStatistics() {
        long totalUsers = countTotalUsers();
        long adminUsers = countAdminUsers();
        long regularUsers = countRegularUsers();
        long activeUsers = countActiveUsers();
        long inactiveUsers = countInactiveUsers();
        
        return new long[]{totalUsers, adminUsers, regularUsers, activeUsers, inactiveUsers};
    }
}
