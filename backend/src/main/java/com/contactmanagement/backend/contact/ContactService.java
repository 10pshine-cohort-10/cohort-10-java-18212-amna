
package com.contactmanagement.backend.contact;

import com.contactmanagement.backend.user.User;
import com.contactmanagement.backend.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.contactmanagement.backend.user.UserExceptions.UserNotFoundException;
@Service
@Transactional
public class ContactService {

    private final ContactRepository contactRepository;
    private final UserRepository userRepository;

    public ContactService(
            ContactRepository contactRepository,
            UserRepository userRepository) {
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
    }

    public Contact createContact(String identifier, Contact contact) {
        User user = findUser(identifier);
        contact.setUser(user);
        return contactRepository.save(contact);
    }

    @Transactional(readOnly = true)
    public Page<Contact> getAllContacts(String identifier, Pageable pageable) {
        User user = findUser(identifier);
        return contactRepository.findAllByUser(user, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Contact> searchContacts(
            String identifier,
            String keyword,
            Pageable pageable) {

        User user = findUser(identifier);
        String searchKeyword = keyword.trim();

        if (searchKeyword.isEmpty()) {
            return contactRepository.findAllByUser(user, pageable);
        }

        return contactRepository
                .findByUserAndFirstNameContainingIgnoreCaseOrUserAndLastNameContainingIgnoreCaseOrUserAndEmailContainingIgnoreCaseOrUserAndPhoneContaining(
                        user, searchKeyword,
                        user, searchKeyword,
                        user, searchKeyword,
                        user, searchKeyword,
                        pageable
                );
    }

    @Transactional(readOnly = true)
    public Contact getContactById(String identifier, Long contactId) {
        User user = findUser(identifier);

        return contactRepository.findByIdAndUser(contactId, user)
                .orElseThrow(() ->
                        new IllegalArgumentException("Contact not found"));
    }

    public Contact updateContact(
            String identifier,
            Long contactId,
            Contact updatedContact) {

        Contact existingContact = getContactById(identifier, contactId);

        existingContact.setFirstName(updatedContact.getFirstName());
        existingContact.setLastName(updatedContact.getLastName());
        existingContact.setEmail(updatedContact.getEmail());
        existingContact.setPhone(updatedContact.getPhone());
        existingContact.setAddress(updatedContact.getAddress());
        existingContact.setCompany(updatedContact.getCompany());
        existingContact.setNotes(updatedContact.getNotes());

        return contactRepository.save(existingContact);
    }

    public void deleteContact(String identifier, Long contactId) {
        Contact contact = getContactById(identifier, contactId);
        contactRepository.delete(contact);
    }

    private User findUser(String identifier) {
        return userRepository.findByEmail(identifier)
                .or(() -> userRepository.findByPhone(identifier))
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}
