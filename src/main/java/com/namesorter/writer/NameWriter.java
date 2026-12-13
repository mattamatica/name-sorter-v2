package com.namesorter.writer;

import java.io.IOException;
import java.util.List;
import com.namesorter.model.PersonName;

public interface NameWriter {

    void write(List<PersonName> names) throws IOException;
}
