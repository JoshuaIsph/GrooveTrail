
# Abnahmetest
Der Abnahmetest wurde am **03.06** und **05.06** vor Ort von **Johannes Appelt**, **David Chapman**, **Felix Chesi**, **Marcel Eiter**, **Jan Moosbrugger** und **Markus Schieferer** aus Team **G3T1** durchgeführt.

## 1. Ergebnis
Die Systemübernahme hat im Proseminar am 02.06.2025 statt. Es wurden ingesamt 17 Testfälle im Testdrehbuch für das Frontend zur Verfügung gestellt. Testdaten waren keine Vorhanden, diese wurden im Testvorgang selbst im Frontend angelegt.

Nach dem Aufsetzten des Systems wurden die Backend Unit/Integrationtests ausgeführt. Anschließend wurden die Testfälle des Testdrehbuchs abgearbeitet. Das System ist funktionsfähig, jedoch gibt es Probleme mit den Berechtigungen und dem Datenaustausch vom Arduino zum Rest des Systems. Der Datenaustausch vom System zum Arduino funktionert.

Wir kommen somit zu dem Ergebnis, dass das System zwar funktioniert, aber durch die Berechtigungsprobleme kommt es zu großen Abweichungen bei den Testfällen des Testdrehbuchs.

## 2. Funktionalität
Der Datenaustausch zwischen der Webapp/Backend, dem Raspberry Pi und dem Arduino funktioniert in der Reihenfolge. Vom Arduino zum Backend funktioniert der Datenaustausch nicht, wenn Buttons am Arduino betätigt werden kommt es zu keinen Änderungen im Frontend (z.B. stoppen des Playback). Eingaben von der Webapp werden mitunter erst sehr zeitverzögert am Arduino angezeigt.

Mit der Rolle `NET_ADMIN` können Netzwerke, Cluster und Gebäude angelegt werden. Wenn man einen Raum anlegen möchte kommt es zu einem `BAD REQUEST 403` im Backend und es wird kein Raum angelgt. Im Frontend wird keine Fehlermeldung od. ähnliches angezeigt, die den Benutzer informiert, dass es zu einem Fehler gekommen ist.

In der Webapp kann man noch keine Playlists favorisieren oder filtern, was jedoch im Softwarekonzept aufgezählt wird. 

## 3. Performanz, Fehlertoleranz und Stabilität
Bei Verbindungsabbruch des Arduinos versucht der Raspberry Pi sofort die Verbindung wiederherzustellen, wenn auch keine Fehlermeldung angezeigt wird. Auch nach einem Neustart des Raspberry Pis verbinden sich alle Systemkomponenten problemlos erneut. Der Systemstatus wird dabei allerdings nicht in der Webapp angezeigt.

Gelöschte Raspberry Pis oder Sensorstationen haben, aufgrund der inkrementell vergebenen IDs keine Auswirkung auf das restliche System.
Raspberry Pis können erst gelöscht werden, wenn alle zugehörigen Sensorstationen ebenfalls gelöscht werden. Allerdings führt der Versuch einen Raspberry Pi mit verbundenen Sensorstationen zu keinerlei Feedback im Frontend.

## 4. Usability
Zielgruppe: Administrator

Das Admin-Dashboard ist nicht sehr intuitiv gestaltet. Durch viele verschachtelte Untermenüs ist das Anlegen von neuen Netzwerken, Cluster, Räume und Sensorstationen nicht sehr übersichtlich und komplizierter gestaltet als es sein muss.
Mit dem `Return` Button oben rechts auf der Website springt man immer auf die Homepage zurück, anstatt auf die vorherige Seite. Das ist für eine effiziente Verwendung der Website/des Admin-Dashboards hinderlich.

Zielgruppe: Benutzer

Insgesamt ist die Usability für die Zielgruppe Benutzer angemessen. Jeder `Play Playlist` Button öffnet einen Dialog, somit sind es etwas viele Dialoge bis ein Playback gestartet werden kann, was als etwas störend auffällt. Die Playback Übersicht ist gewöhnungsbedürftig.
Jeder Benutzer hat Zugriff auf das Admin-Dashboard, das sollte nicht sein.


## 5. Testdrehbuch
Das Testdrehbuch wurde nicht nach der Vorlage erstellt. Somit ist nicht ganz klar was die Testeingangskriterien sind und welche Testdaten zur Verfügung gestellt werden. die Testfälle sind gut beschrieben, jedoch fehlt ein Ausgangszustand und ein erwarteter Ergebniszustand.
Dadurch das die Vorlage nicht verwendet worden ist, ist auch nicht klar angeführt, wie der Ausgang der Testfälle bewertet werden soll. 

## 6. Weitere Auffälligkeiten
Trotz der Nutzung von React sind leider alle Seiten mehr oder weniger statisch aufgebaut. Die Benutzerfreundlichkeit könnte durch die Verwendung von React-Komponenten wesentlich verbessert werden.

Bei den Berechtigungen gibt es einige Probleme. Die Berechtigungen der bestehenden Usern ist nicht sehr logisch, da einige Funktionalitäten nur mit der `SYS_ADMIN` Rolle verwendet werden können und die Benutzer `user1` und `admin` nicht wie angegeben diese Rolle haben. Das der `admin` Benutzer nur die Rolle `NET_USER` hat und das er trotzdem Benutzer verwalten kann ist nicht gerade nachvollziehbar.

Beim Hinzufügen eines TimedPlaybacks mit derselben Start- und Endzeit wird keine Fehlermeldung angezeigt, obwohl das TimedPlayback nicht gespeichert wird.

## 7. Tabellarische Aufstellung festgestellter Mängel
| **Test Case:**                                                           | **Beobachtete Abweichung** | **Klassifizierung** |
|--------------------------------------------------------------------------|----------------------------|---------------------|
|1. Anmeldung                                                              | keine Abweichungen beobachtet | [x] OK |
|2. Neues Netzwerk anlegen                                                 | es ist möglich mehrere Netzwerke mit dem gleichen Namen anzulegen | [x] OK |
|3. Gebäude zum Netzwerk hinzufügen                                        | es ist möglich mehrere Gebäude mit dem gleichen Namen anzulegen | [x] OK |
|4. Räume hinzufügen                                                       | Mit dem User admin (nur Rolle NET_USER) kann kein Raum angelegt werden | [x] große Abweichungen |
|5. Cluster erstellen                                                      | Mit dem User admin (nur Rolle NET_USER) kann kein Cluster angelegt werden | [x] große Abweichungen |
|6. Cluster Mergen und Splitten                                            | Mit dem User admin (nur Rolle NET_USER) kann kein Merge/Split ausgeführt werden | [x] große Abweichungen |
|7. Raspberry Pi hinzufügen                                                | Mit dem User admin (nur Rolle NET_USER) kann kein Raspberry Pi hinzugefügt werden | [x] große Abweichungen |
|8. Sensorstation hinzufügen (entweder im Buildings Tab oder Clusters Tab) | Mit dem User admin (nur Rolle NET_USER) kann keine Sensorstation hinzugefügt werden | [x] große Abweichungen |
|9. Zeitgesteuerte Wiedergabe einrichten | Mit dem User admin (nur Rolle NET_USER) kann keine Zeitgesteuerte Wiedergabe eingerichtet werden | [x] große Abweichungen |
|10. Nutzer zum Netzwerk hinzufügen | keine Abweichungen beobachtet | [x] OK |
|11. Mode Config | Mit dem User admin (nur Rolle NET_USER) kann kein Modus konfiguriert werden | [x] große Abweichungen |
|12. User hinzufügen | keine Abweichungen beobachtet | [x] OK |
|13. Editieren | Username nicht änderbar | [x] große Abweichungen |
|14. Playlist erstellen | keine Abweichungen beobachtet  | [x] OK |
|15. Playlist bearbeiten | keine Abweichungen beobachtet  | [x] OK |
|16. Playlist starten | keine Abweichungen beobachtet  | [x] OK |
|17. Playlist steuern (Skip & Stop) | keine Abweichungen beobachtet  | [x] OK |

| **Backend Unit/Integration Test** | **Methode**              | **Fehler**                      |
|-----------------------------------|--------------------------|---------------------------------|
| RaspberryControllerTest           | testGetRaspberrySettings | DataIntegrityViolationException |
| TimedPlaybackIntegrationTest      | testCreateTimeFrame      | assertionError 404              |
| TimedPlaybackIntegrationTest      | testUpdateTimeFrame      | assertionError 404              |
