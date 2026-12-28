
package com.contactmanagement.backend.contact;

import com.contactmanagement.backend.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContactRepository extends JpaRepository<Contact, Long> {

    Page<Contact> findAllByUser(User user, Pageable pageable);

    Optional<Contact> findByIdAndUser(Long id, User user);

    boolean existsByEmailAndUser(String email, User user);

    boolean existsByPhoneAndUser(String phone, User user);

    Page<Contact> findByUserAndFirstNameContainingIgnoreCaseOrUserAndLastNameContainingIgnoreCaseOrUserAndEmailContainingIgnoreCaseOrUserAndPhoneContaining(
            User user1, String firstName,
            User user2, String lastName,
            User user3, String email,
            User user4, String phone,
            Pageable pageable
    );
}
