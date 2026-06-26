package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ContactRepository(private val contactDao: ContactDao) {

    val allContacts: Flow<List<Contact>> = contactDao.getAllContacts()

    fun getContactById(id: Long): Flow<Contact?> {
        return contactDao.getContactById(id)
    }

    suspend fun getContactByIdSuspend(id: Long): Contact? {
        return contactDao.getContactByIdSuspend(id)
    }

    fun searchContacts(query: String): Flow<List<Contact>> {
        return contactDao.searchContacts(query)
    }

    suspend fun insertContact(contact: Contact): Long {
        return contactDao.insertContact(contact)
    }

    suspend fun updateContact(contact: Contact) {
        contactDao.updateContact(contact)
    }

    suspend fun deleteContact(contact: Contact) {
        contactDao.deleteContact(contact)
    }

    suspend fun deleteContactById(id: Long) {
        contactDao.deleteContactById(id)
    }

    suspend fun seedDatabaseIfEmpty() {
        val current = contactDao.getAllContacts().first()
        if (current.isEmpty()) {
            val initialContacts = listOf(
                Contact(
                    fullName = "Alice Brown",
                    phoneNumber = "+1 (555) 123-4567",
                    emailAddress = "alice@email.com",
                    company = "TechFlow",
                    notes = "Product Manager at TechFlow. Always very structured and responsive.",
                    photoUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDLheVwLrAEHCQeG86qcS-D1VlFySb3Qu7WMKHiK_LZ0DYXGRzfC4-wMo1A2ewwDT11BsZdNS-UXo384K3IAPfjk8cK06vqzVsVTWAPi6IeNJZGl0i1NYU89HPyaiTAzplFOWS3nEP2nwzMK4-4GrcD4idUH-NgQC-4nkl1dLTFhBTaw1-O2zLjrcfYKNgI9zEPzSeHuSQ4rfFbxjHZqnhwBBkiugbJeFxPKCIv7ycy_3mlSpxqAEaKARtI9QhvqRCrQD9hL7n52f9Y",
                    category = "Work",
                    isFavorite = true,
                    lastContacted = System.currentTimeMillis() - 3600000L * 2 // 2 hours ago
                ),
                Contact(
                    fullName = "Bob Smith",
                    phoneNumber = "+1 (555) 987-6543",
                    emailAddress = "bob.smith@work.com",
                    company = "CorpInc",
                    notes = "Met at the Q3 tech conference. Interested in our new enterprise solutions. Follow up next month regarding the beta program.",
                    photoUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAkXw4MhRjdoU_eRxy_bgfNl0ta8bOGQyvdRWeZ7n5bICJ_QnJD1IUjPSvx7-i4GU6-JlCMgqHrU56sYheiEOsLSjywBYq_sbTeFoM5IULffON9S1fOw_dnRScriKqJK68VrQ7Xs5Bp8UweTR_vL0UyU-67ZZIF5SZfmuNqcrz4mgIm3eXbGFQHE_S_bbDU8ro5tRULWkQ_O1oSJURcRhlUyeg4oNq8bfn000rP46FWiyWaRh5FiY-FS-Yqq4rrh7FKguNwOdlPjgyI",
                    category = "Work",
                    isFavorite = true,
                    lastContacted = System.currentTimeMillis() - 3600000L * 24 // 1 day ago
                ),
                Contact(
                    fullName = "Charlie Davis",
                    phoneNumber = "+1 (555) 456-7890",
                    emailAddress = "charlie@email.com",
                    company = "Self-Employed",
                    notes = "Family contact. Great organizer for family events.",
                    photoUrl = null,
                    category = "Family",
                    isFavorite = false
                ),
                Contact(
                    fullName = "Chloe Evans",
                    phoneNumber = "+1 (555) 222-3333",
                    emailAddress = "chloe@email.com",
                    company = "Tech Corp",
                    notes = "Technical Lead at Tech Corp. Very knowledgeable about AI and Kotlin.",
                    photoUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCA7ca-b8bkjiR3R2597uldFh-xklVYN2j-XczL1JmYq-DOOJkciSve2F40E3XYwg3Z9QEpevq5TfGQGk_6dmYnR5KmoyMuhVuB438iDz7U5fF7p1ZBpw-wr8t4a_cZCzfn6hax9l5D5qlG5oMwpgB-XCV_IzAYCypt0MJjijncK5-iJnLx-8yXM4RcfEqZJoqWlzw78ni5UbP_WCyyy1IvpiC6pjgmpwTkSZK6q0iPdPU44TEp2gBp8rXZHA23zm2zCBu3z-05H8un",
                    category = "Work",
                    isFavorite = false,
                    lastContacted = System.currentTimeMillis() - 3600000L * 48 // 2 days ago
                ),
                Contact(
                    fullName = "David Miller",
                    phoneNumber = "+1 (555) 777-8888",
                    emailAddress = "david@email.com",
                    company = "None",
                    notes = "College friend. Likes basketball and gaming.",
                    photoUrl = null,
                    category = "Friends",
                    isFavorite = false
                )
            )
            for (contact in initialContacts) {
                contactDao.insertContact(contact)
            }
        }
    }
}
