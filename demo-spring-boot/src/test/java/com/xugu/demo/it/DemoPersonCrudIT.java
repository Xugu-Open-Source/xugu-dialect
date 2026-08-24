package com.xugu.demo.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import com.xugu.demo.entity.DemoPerson;
import com.xugu.demo.repository.DemoPersonRepository;
import com.xugu.demo.support.XuguIntegrationGate;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * Gated IT: Spring Boot + JPA full CRUD against real XuguDB (A-IDN-003/004).
 * Default {@code mvn test} skips (gate off). Enable with
 * {@code -Dxugu.run.integration=true} or env {@code XUGU_RUN_IT=true}.
 */
@SpringBootTest
@EnabledIf( "com.xugu.demo.support.XuguIntegrationGate#isEnabled" )
@TestPropertySource(properties = {
		"xugu.demo.startup-crud=false"
})
@Transactional
class DemoPersonCrudIT {

	@Autowired
	private DemoPersonRepository repository;

	@PersistenceContext
	private EntityManager entityManager;

	@BeforeAll
	static void emitEngineConnectedMarker() throws Exception {
		// Control-plane integration gate: stderr marker proves a real engine connection
		// (surefire swallows stdout). Same env/defaults as application.yml.
		String url = System.getenv( "XUGU_JDBC_URL" );
		if ( url == null || url.isBlank() ) {
			url = "jdbc:xugu://127.0.0.1:5138/SYSTEM?compatiblemode=NONE";
		}
		String user = System.getenv( "XUGU_USER" );
		if ( user == null || user.isBlank() ) {
			user = "SYSDBA";
		}
		String password = System.getenv( "XUGU_PASSWORD" );
		if ( password == null || password.isBlank() ) {
			password = "SYSDBA";
		}
		try ( Connection c = DriverManager.getConnection( url, user, password ) ) {
			System.err.println( "XUGU_ENGINE_CONNECTED product=" + c.getMetaData().getDatabaseProductVersion() );
		}
	}

	@AfterEach
	void cleanupRows() {
		repository.deleteAll();
	}

	@Test
	void persistAndFindPerson() {
		assertTrue( XuguIntegrationGate.isEnabled() );

		DemoPerson saved = repository.save( new DemoPerson( "it-person" ) );
		assertNotNull( saved.getId(), "IDENTITY id must be backfilled" );
		assertTrue( saved.getId() > 0 );

		repository.flush();
		entityManager.clear();

		DemoPerson found = repository.findById( saved.getId() )
				.orElseThrow( () -> new AssertionError( "findById returned empty" ) );
		assertEquals( "it-person", found.getName() );
		assertEquals( saved.getId(), found.getId() );
	}

	/** A-IDN-004: update + delete round-trip (full CRUD beyond persist+find). */
	@Test
	void updateAndDeletePerson() {
		assertTrue( XuguIntegrationGate.isEnabled() );

		DemoPerson saved = repository.save( new DemoPerson( "crud-before" ) );
		Long id = saved.getId();
		assertNotNull( id );
		repository.flush();
		entityManager.clear();

		DemoPerson toUpdate = repository.findById( id )
				.orElseThrow( () -> new AssertionError( "missing row before update" ) );
		toUpdate.setName( "crud-after" );
		repository.save( toUpdate );
		repository.flush();
		entityManager.clear();

		DemoPerson updated = repository.findById( id )
				.orElseThrow( () -> new AssertionError( "missing row after update" ) );
		assertEquals( "crud-after", updated.getName() );

		repository.delete( updated );
		repository.flush();
		entityManager.clear();

		assertFalse( repository.findById( id ).isPresent(), "row must be gone after delete" );
	}
}
