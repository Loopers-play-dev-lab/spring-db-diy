package study.cglib;

public class Greeter {

    private final String name;

    public Greeter() {
        this("anonymous");
    }

    public Greeter(String name) {
        this.name = name;
        System.out.println("Greeter 생성자 호출: " + name);
    }

    @Logging
    public String hello(String target) {
        return name + ": hello, " + target;
    }

    public String helloTwice(String target) {
        return hello(target) + " / " + hello(target);
    }

    public String fail() {
        throw new IllegalStateException("실패");
    }

    public final String bye() {
        return name + ": bye";
    }
}
