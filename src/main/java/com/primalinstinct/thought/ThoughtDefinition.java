package com.primalinstinct.thought;
import java.util.ArrayList;
import java.util.List;
public final class ThoughtDefinition{
    public String id="",text="",kind="opening";
    public List<String> requires=new ArrayList<>(),prefers=new ArrayList<>(),forbids=new ArrayList<>();
    public int weight=1,revision=1;
}
