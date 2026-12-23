package ru.daru_jo.service.db;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import ru.daru_jo.entity.Bond;
import ru.daru_jo.entity.OrderAccount;
import ru.daru_jo.repository.BondRepository;
import ru.daru_jo.specifications.Specifications;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BondService {
    private BondRepository bondRepository;

    @Autowired
    public void setBondRepository(BondRepository bondRepository) {
        this.bondRepository = bondRepository;
    }
    private final Sort sort = Sort.by("orderAccount", "type", "date", "code");
    public List<Bond> findAll(OrderAccount orderAccount, String type) {
        return findAll(orderAccount,type,sort);
    }
    public List<Bond> findAll(OrderAccount orderAccount, String type, Sort sort) {
        Specification<Bond> specification = Specification.unrestricted();
        specification = Specifications.eq(specification,"orderAccount", orderAccount);
        specification = Specifications.eq(specification,"type",type);
        return bondRepository.findAll(specification,sort);
    }
    public List<Bond> findAll(OrderAccount orderAccount, List<String> types) {
        return findAll(orderAccount, types, sort);
    }
    public List<Bond> findAll(OrderAccount orderAccount, List<String> types, Sort sort) {
        Specification<Bond> specification = Specification.unrestricted();
        specification = Specifications.eq(specification,"orderAccount", orderAccount);
        specification = Specifications.in(specification,"type",types);
        return bondRepository.findAll(specification,sort);
    }

    public void save(Bond bond) {
        bondRepository.save(bond);
    }

    public void delete(OrderAccount orderAccount){
        bondRepository.deleteBondByOrderAccount(orderAccount);
    }
    // todo убрать вследующий раз
    @PostConstruct
    private void init(){
        bondRepository.findAll().forEach(bond -> {
            bond.setCode(Arrays.stream(bond.getCode().trim().split(" ", -1))
                    .limit(4)
                    .collect(Collectors.joining(" ")));
            bondRepository.save(bond);

        });
    }
}
