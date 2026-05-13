package es.ubu.lsi.service;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

/**
 * Singleton to obtain entity managers.
 * 
 * @author <a href="mailto:mpx1019@alu.ubu.es">Maksim Pitinov</a>
 * @since 1.0
 */
public class PersistenceFactorySingleton {

	/** 
	 * Name of the persistence-unit.
	 */
	// WARNING: review with your current persistence.xml
	private static final String PERSISTENCE_CONTEXT_NAME = "Catering";

	/** Singleton variable. */
	private EntityManagerFactory emf;
	
	/** Singleton instance. */
	private static PersistenceFactorySingleton singleton = new PersistenceFactorySingleton();

	/** Constructor. */
	private PersistenceFactorySingleton() {
		emf = Persistence.createEntityManagerFactory(PERSISTENCE_CONTEXT_NAME);
	}

	/**
	 * Gets a new entity manager.
	 * 
	 * @return entity manager
	 */
	public static EntityManager getEntityManager() {
		EntityManager em = null;
		synchronized (singleton) {
			em = singleton.emf.createEntityManager();
		}
		return em;
	}

	/**
	 * Closes the entity manager factory if it is open.
	 */
	public static void close() {
		if (singleton.emf.isOpen()) {
			singleton.emf.close();
		}
	}
}
