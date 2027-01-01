package ru.daru_jo.repository;

import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import ru.daru_jo.model.FileModel;

public interface FileModelRepository extends CrudRepository<@NonNull FileModel, @NonNull Long>, JpaSpecificationExecutor<@NonNull FileModel> {
}