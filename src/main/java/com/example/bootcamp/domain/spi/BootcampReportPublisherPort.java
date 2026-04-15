package com.example.bootcamp.domain.spi;

import com.example.bootcamp.domain.model.Bootcamp;

public interface BootcampReportPublisherPort {
    void publishBootcampRegistered(Bootcamp bootcamp);
}
