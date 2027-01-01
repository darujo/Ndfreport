package ru.daru_jo.service.db;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import ru.daru_jo.entity.Expenditure;
import ru.daru_jo.entity.OrderAccount;
import ru.daru_jo.repository.ExpenditureRepository;
import ru.daru_jo.specifications.Specifications;

import java.util.List;

@Service
public class ExpenditureService {
    private ExpenditureRepository expenditureRepository;

    @Autowired
    public void setExpenditureRepository(ExpenditureRepository expenditureRepository) {
        this.expenditureRepository = expenditureRepository;
    }

    public void save(Expenditure expenditure){
        expenditureRepository.save(expenditure);
    }

    public List<Expenditure> findAll(OrderAccount orderAccount,String type){
        Specification<Expenditure> specification = Specification.unrestricted();
        specification = Specifications.eq(specification,"orderAccount", orderAccount);
        specification = Specifications.eq(specification,"operationType", type);
        return expenditureRepository.findAll(specification, Sort.by("orderAccount").and(Sort.by("category").and(Sort.by("companyName").and(Sort.by("timestamp")))));
    }
    public void delete(OrderAccount orderAccount){
        expenditureRepository.deleteExpenditureByOrderAccount(orderAccount);
    }
}
