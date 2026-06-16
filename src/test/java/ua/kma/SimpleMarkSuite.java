package ua.kma;

import org.junit.platform.suite.api.IncludeTags;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses(TestMarkCalc.class)
@IncludeTags("simple")
public class SimpleMarkSuite {
}
