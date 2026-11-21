package com.codex.composer.api.v1.networking.struct;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

public class PacketHandler {
    public interface Handler0<C> { void handle(C context); }
    public interface Handler1<C, A1> { void handle(A1 arg1, C context); }
    public interface Handler2<C, A1, A2> { void handle(A1 arg1, A2 arg2, C context); }
    public interface Handler3<C, A1, A2, A3> { void handle(A1 arg1, A2 arg2, A3 arg3, C context); }
    public interface Handler4<C, A1, A2, A3, A4> { void handle(A1 arg1, A2 arg2, A3 arg3, A4 arg4, C context); }
    public interface Handler5<C, A1, A2, A3, A4, A5> { void handle(A1 arg1, A2 arg2, A3 arg3, A4 arg4, A5 arg5, C context); }
    public interface Handler6<C, A1, A2, A3, A4, A5, A6> { void handle(A1 arg1, A2 arg2, A3 arg3, A4 arg4, A5 arg5, A6 arg6, C context); }
    public interface Handler7<C, A1, A2, A3, A4, A5, A6, A7> { void handle(A1 arg1, A2 arg2, A3 arg3, A4 arg4, A5 arg5, A6 arg6, A7 arg7, C context); }
    public interface Handler8<C, A1, A2, A3, A4, A5, A6, A7, A8> { void handle(A1 arg1, A2 arg2, A3 arg3, A4 arg4, A5 arg5, A6 arg6, A7 arg7, A8 arg8, C context); }
    public interface Handler9<C, A1, A2, A3, A4, A5, A6, A7, A8, A9> { void handle(A1 arg1, A2 arg2, A3 arg3, A4 arg4, A5 arg5, A6 arg6, A7 arg7, A8 arg8, A9 arg9, C context); }
    public interface Handler10<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10> { void handle(A1 arg1, A2 arg2, A3 arg3, A4 arg4, A5 arg5, A6 arg6, A7 arg7, A8 arg8, A9 arg9, A10 arg10, C context); }
    public interface Handler11<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11> { void handle(A1 arg1, A2 arg2, A3 arg3, A4 arg4, A5 arg5, A6 arg6, A7 arg7, A8 arg8, A9 arg9, A10 arg10, A11 arg11, C context); }
    public interface Handler12<C, A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12> { void handle(A1 arg1, A2 arg2, A3 arg3, A4 arg4, A5 arg5, A6 arg6, A7 arg7, A8 arg8, A9 arg9, A10 arg10, A11 arg11, A12 arg12, C context); }

    public static boolean shouldMakeHandler(Side side) {
        return side.serverbound() || FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }
}
