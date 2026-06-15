package ru.secretfriend.network;

public enum ProtectionLevel {
    LEVEL_0("Без защиты", "Прямое соединение", false, false),
    LEVEL_1("Прокси", "Скрытие IP", true, false),
    LEVEL_2("Туннель", "Шифрование (Protobuf)", false, true),
    LEVEL_3("Прокси + Туннель", "Полное скрытие", true, true);

    private final String name;
    private final String description;
    private final boolean useProxy;
    private final boolean useTunnel;

    ProtectionLevel(String name, String description, boolean useProxy, boolean useTunnel) {
        this.name = name;
        this.description = description;
        this.useProxy = useProxy;
        this.useTunnel = useTunnel;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isUseProxy() { return useProxy; }
    public boolean isUseTunnel() { return useTunnel; }

    @Override
    public String toString() {
        return name + " - " + description;
    }
}