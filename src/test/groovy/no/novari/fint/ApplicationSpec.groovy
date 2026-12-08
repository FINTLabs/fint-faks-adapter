package no.novari.fint

import no.fint.event.model.Event
import no.fint.event.model.Operation
import no.fint.event.model.ResponseStatus
import no.novari.fint.provider.adapter.sse.SseInitializer
import no.novari.fint.provider.fiks.service.handlers.UpdateSakHandler
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpStatus
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import spock.lang.Specification

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = [
        'fint.adapter.organizations=fintlabs.no',
        'fint.oauth.access-token-uri=',
        'fint.internal-files.type=FILE',
        'fint.fiks.svarut.org-id=test.no',
        'fint.fiks.svarut.service-url=http://127.0.0.1:1/svarut',
        'fint.faks.delay.initial=3600000'
])
@AutoConfigureObservability
@ActiveProfiles('test')
class ApplicationSpec extends Specification {
    @MockitoBean
    SseInitializer sseInitializer

    @Autowired
    TestRestTemplate http

    @Autowired
    UpdateSakHandler sakHandler

    def 'UPDATE_SAK rejects a document without a title on #operation'() {
        given:
        def event = new Event(operation: operation, query: 'mappeid/2026/1', orgId: 'test.no',
                data: [[tittel: 'Sak', journalpost: [[tittel: 'Journalpost', dokumentbeskrivelse: [[tittel: ' ']]]]]])

        when:
        sakHandler.accept(event)

        then:
        event.responseStatus == ResponseStatus.REJECTED
        event.statusCode == 'VALIDATION_FAILURE'
        event.problems*.field.contains('journalpost[0].dokumentbeskrivelse[0].tittel')

        where:
        operation << [Operation.CREATE, Operation.UPDATE]
    }

    def 'UPDATE_SAK accepts a valid journal post on an existing case'() {
        given:
        def create = new Event(operation: Operation.CREATE, orgId: 'test.no', data: [[tittel: 'Sak']])
        sakHandler.accept(create)
        assert create.responseStatus == ResponseStatus.ACCEPTED
        def file = [href: 'https://example.test/arkiv/noark/dokumentfil/systemid/testfil']
        def document = [tittel: 'Vedtak', dokumentobjekt: [[_links: [referanseDokumentfil: [file]]]]]
        def update = new Event(operation: Operation.UPDATE, orgId: 'test.no',
                query: 'systemid/' + create.data.first().systemId.identifikatorverdi,
                data: [[journalpost: [[tittel: 'Journalpost', dokumentbeskrivelse: [document]]]]])

        when:
        sakHandler.accept(update)

        then:
        update.responseStatus == ResponseStatus.ACCEPTED
        update.data.first().journalpost.first().dokumentbeskrivelse.first().dokumentstatus.first().href.endsWith('/KLART_TIL_SVARUT')
    }

    def 'Application starts with REST and FINT OAuth and exposes existing monitoring paths'() {
        expect:
        http.getForEntity('/health', Map).body.status == 'UP'
        http.getForEntity('/prometheus', String).statusCode == HttpStatus.OK
        http.getForEntity('/metrics', Map).statusCode == HttpStatus.OK
    }
}
