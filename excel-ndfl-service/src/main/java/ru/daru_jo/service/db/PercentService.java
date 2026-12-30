package ru.daru_jo.service.db;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import ru.daru_jo.entity.OrderAccount;
import ru.daru_jo.entity.Percent;
import ru.daru_jo.repository.PercentRepository;
import ru.daru_jo.specifications.Specifications;

import java.util.List;

@Service
public class PercentService {
    private PercentRepository percentRepository;

    @Autowired
    public void setPercentRepository(PercentRepository percentRepository) {
        this.percentRepository = percentRepository;
    }

    public List<Percent> findAll(OrderAccount orderAccount, String type, Boolean plus, Sort sort) {
        Specification<Percent> specification = Specification.unrestricted();
        specification = Specifications.eq(specification,"orderAccount", orderAccount);
        specification = Specifications.eq(specification,"type",type);
        if(plus != null) {
            if (plus) {
                specification = Specifications.ge(specification, "amount", 0.0);
            } else {
                specification = Specifications.lt(specification, "amount", 0.0);
            }
        }
        return percentRepository.findAll(specification,sort);
    }

    public void save(Percent percent) {
        percentRepository.save(percent);
    }

    public void delete(OrderAccount orderAccount){
        percentRepository.deletePercentByOrderAccount(orderAccount);
    }
}
