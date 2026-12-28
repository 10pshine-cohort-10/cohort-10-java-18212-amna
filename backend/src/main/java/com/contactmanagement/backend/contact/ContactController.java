
package com.contactmanagement.backend.contact;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    private static final int MAX_PAGE_SIZE = 100;

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public ResponseEntity<Contact> createContact(
            Authentication authentication,
            @RequestBody Contact contact) {

        Contact savedContact = contactService.createContact(
                authentication.getName(), contact);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedContact);
    }

    @GetMapping
    public ResponseEntity<Page<Contact>> getAllContacts(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        validatePagination(page, size);

        Pageable pageable = PageRequest.of(page, size);

        Page<Contact> contacts = contactService.getAllContacts(
                authentication.getName(), pageable);

        return ResponseEntity.ok(contacts);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<Contact>> searchContacts(
            Authentication authentication,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        validatePagination(page, size);

        Pageable pageable = PageRequest.of(page, size);

        Page<Contact> contacts = contactService.searchContacts(
                authentication.getName(), keyword, pageable);

        return ResponseEntity.ok(contacts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Contact> getContactById(
            Authentication authentication,
            @PathVariable Long id) {

        Contact contact = contactService.getContactById(
                authentication.getName(), id);

        return ResponseEntity.ok(contact);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Contact> updateContact(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody Contact contact) {

        Contact updatedContact = contactService.updateContact(
                authentication.getName(), id, contact);

        return ResponseEntity.ok(updatedContact);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContact(
            Authentication authentication,
            @PathVariable Long id) {

        contactService.deleteContact(authentication.getName(), id);

        return ResponseEntity.noContent().build();
    }

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new InvalidPaginationException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidPaginationException(
                    "Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
    }
}
