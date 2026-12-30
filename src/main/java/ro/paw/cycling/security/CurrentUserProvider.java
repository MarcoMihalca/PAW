package ro.paw.cycling.security;

import java.util.Optional;

/**
 * Abstracție pentru obținerea identității utilizatorului autentificat curent.
 * Elimină dependența statică de SecurityContextHolder din servicii (DI & DIP).
 */
public interface CurrentUserProvider {

    Optional<String> getCurrentUserEmail();
}
