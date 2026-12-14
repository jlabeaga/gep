package com.example.gep.application.catalog;

import com.example.gep.domain.catalog.Activity;
import com.example.gep.domain.catalog.ActivityRepository;
import com.example.gep.domain.shared.Code;
import org.springframework.stereotype.Service;

/** Use cases of the {@link Activity} catalog. */
@Service
public class ActivityService extends CatalogService<Activity> {

    public ActivityService(ActivityRepository repository) {
        super(repository, "Activity");
    }

    @Override
    protected Activity newItem(Code code, String name) {
        return Activity.create(code, name);
    }
}
