package com.namesorter.reader;

import java.io.IOException;
import java.util.List;

public interface NameReader {

    List<String> readNames() throws IOException;
}
