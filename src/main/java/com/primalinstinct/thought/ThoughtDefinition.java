package com.primalinstinct.thought;

import java.util.ArrayList;
import java.util.List;

public final class ThoughtDefinition {
    public String id = "";
    public String text = "";
    public String kind = "opening";
    public List<String> requires = new ArrayList<>();
    public List<String> prefers = new ArrayList<>();
    public List<String> forbids = new ArrayList<>();
    public int weight = 1;
}
