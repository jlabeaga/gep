package com.example.gep.infrastructure.persistence.timesheet;

import com.example.gep.domain.timesheet.TimeEntry;
import com.example.gep.domain.timesheet.Timesheet;
import com.example.gep.domain.timesheet.TimesheetLine;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Domain ↔ entities, three levels deep: MapStruct maps the nested lists with the element methods.
 * Lines have no identity in the domain, so the entity id is never mapped: every save inserts them.
 */
@Mapper
interface TimesheetEntityMapper {

    Timesheet toDomain(TimesheetEntity entity);

    TimesheetEntity toEntity(Timesheet timesheet);

    TimesheetLine toDomain(TimesheetLineEntity line);

    @Mapping(target = "id", ignore = true)
    TimesheetLineEntity toEntity(TimesheetLine line);

    TimeEntry toDomain(TimeEntryEmbeddable entry);

    TimeEntryEmbeddable toEmbeddable(TimeEntry entry);
}
