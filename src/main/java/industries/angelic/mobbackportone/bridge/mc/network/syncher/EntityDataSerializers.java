package industries.angelic.mobbackportone.bridge.mc.network.syncher;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/network/syncher/EntityDataSerializers")
public final class EntityDataSerializers {

    /** BYTE */
    public static final EntityDataSerializer<Byte> f_135027_ = identity();
    /** INT */
    public static final EntityDataSerializer<Integer> f_135028_ = identity();
    /** FLOAT */
    public static final EntityDataSerializer<Float> f_135029_ = identity();
    /** STRING */
    public static final EntityDataSerializer<String> f_135030_ = identity();
    /** BOOLEAN, stored as a byte */
    public static final EntityDataSerializer<Boolean> f_135035_ = new EntityDataSerializer<Boolean>() {

        @Override
        public Object toWatcher(Boolean value) {
            return (byte) (value ? 1 : 0);
        }

        @Override
        public Boolean fromWatcher(Object stored) {
            return ((Byte) stored) != 0;
        }
    };

    private EntityDataSerializers() {}

    private static <T> EntityDataSerializer<T> identity() {
        return new EntityDataSerializer<T>() {

            @Override
            public Object toWatcher(T value) {
                return value;
            }

            @SuppressWarnings("unchecked")
            @Override
            public T fromWatcher(Object stored) {
                return (T) stored;
            }
        };
    }
}
