package at.qe.skeleton.tests;

import at.qe.skeleton.model.*;
import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

/**
 * Tests to ensure that each entity's implementation of equals conforms to the
 * contract. See {@linkplain http://www.jqno.nl/equalsverifier/} for more
 * information.
 *
 * This class is part of the skeleton project provided for students of the
 * courses "Software Architecture" and "Software Engineering" offered by the
 * University of Innsbruck.
 */
public class EqualsImplementationTest {

    @Test
    public void testUserEqualsContract() {
        Userx user1 = new Userx();
        user1.setId(1L);
        Userx user2 = new Userx();
        user2.setId(2L);


        Playlist playlist1 = new Playlist();
        playlist1.setId(1L);
        Playlist playlist2 = new Playlist();
        playlist2.setId(2L);

        Song song1 = new Song();
        song1.setId(1L);
        Song song2 = new Song();
        song2.setId(2L);

        Cluster cluster1 = new Cluster();
        cluster1.setId(1L);
        Cluster cluster2 = new Cluster();
        cluster2.setId(2L);

        Net net1 = new Net();
        net1.setId(1L);
        Net net2 = new Net();
        net2.setId(2L);

        Raspberry raspberry1 = new Raspberry();
        raspberry1.setId(1L);
        Raspberry raspberry2 = new Raspberry();
        raspberry2.setId(2L);

        EqualsVerifier.forClass(Userx.class)
                .withPrefabValues(Userx.class, user1, user2)
                .withPrefabValues(Playlist.class, playlist1, playlist2)
                .withPrefabValues(Song.class, song1, song2)
                .withPrefabValues(Cluster.class, cluster1, cluster2)
                .withPrefabValues(Net.class, net1, net2)
                .withPrefabValues(Raspberry.class, raspberry1, raspberry2)
                .suppress(Warning.STRICT_INHERITANCE, Warning.ALL_FIELDS_SHOULD_BE_USED)
                .verify();


        EqualsVerifier.forClass(Userx.class).withPrefabValues(Userx.class, user1, user2).suppress(Warning.STRICT_INHERITANCE, Warning.ALL_FIELDS_SHOULD_BE_USED).verify();
    }

    @Test
    public void testUserRoleEqualsContract() {
        EqualsVerifier.forClass(UserxRole.class).verify();
    }

}