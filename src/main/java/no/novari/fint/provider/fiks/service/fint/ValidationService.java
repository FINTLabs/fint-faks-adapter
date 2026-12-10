package no.novari.fint.provider.fiks.service.fint;

import no.fint.event.model.Problem;
import no.novari.fint.model.resource.arkiv.noark.JournalpostResource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.Valid;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ValidationService {

    @Autowired
    private ValidatorFactory validatorFactory;

    private record Journalposter(List<@Valid JournalpostResource> journalpost) {}

    public List<Problem> getJournalpostProblems(List<JournalpostResource> journalposter) {
        return getProblems(new Journalposter(journalposter));
    }

    public List<Problem> getProblems(Object resource) {
        Validator validator = validatorFactory.getValidator();
        return validator.validate(resource)
                .stream()
                .map(violation -> new Problem() {{
                    setField(violation.getPropertyPath().toString());
                    setMessage(violation.getMessage());
                }})
                .collect(Collectors.toList());
    }


}
