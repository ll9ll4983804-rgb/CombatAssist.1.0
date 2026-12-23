package com/combatassist/combat;

public super class AimbotController version 69:0
{
  private static final Field AIMBOT_RANGE:D = double 3.0d;
  private static final Field PLAYERS_ONLY:Z = int 0;
  private static final Field AIMBOT_SPEED:F = float 8.0f;
  private static Field currentTarget:"Lnet/minecraft/world/entity/LivingEntity;";

  public Method "<init>":"()V"
    stack 1  locals 1
  {
         var               0 this:"Lcom/combatassist/combat/AimbotController;";
         aload_0;  // line 13
         invokespecial     Method java/lang/Object."<init>":"()V";
         return;
         endvar            0;
    LineTable:
         line   13:        0
  }

  public static Method getCurrentTarget:"()Lnet/minecraft/world/entity/LivingEntity;"
    stack 1  locals 0
  {
         getstatic         Field currentTarget:"Lnet/minecraft/world/entity/LivingEntity;";  // line 22
         areturn;
    LineTable:
         line   22:        0
  }

  public static Method tick:"(Lnet/minecraft/client/Minecraft;)V"
    stack 2  locals 3
  {
         var               0 client:"Lnet/minecraft/client/Minecraft;";
         aload_0;  // line 26
         getfield          Field net/minecraft/client/Minecraft.player:"Lnet/minecraft/client/player/LocalPlayer;";
         astore_1;
         var               1 player:"Lnet/minecraft/client/player/LocalPlayer;";
         aload_1;  // line 27
         ifnull            L16;
         aload_0;
         getfield          Field net/minecraft/client/Minecraft.level:"Lnet/minecraft/client/multiplayer/ClientLevel;";
         ifnonnull         L21;
  L16:   stack_frame_type  append;  // line 28
           locals_map      class net/minecraft/client/player/LocalPlayer;
         aconst_null;
         putstatic         Field currentTarget:"Lnet/minecraft/world/entity/LivingEntity;";
         return;  // line 29
  L21:   stack_frame_type  same;  // line 32
         getstatic         Field com/combatassist/CombatAssistClientKeybinds.aimbotEnabled:"Z";
         ifne              L32;
         aconst_null;  // line 33
         putstatic         Field currentTarget:"Lnet/minecraft/world/entity/LivingEntity;";
         return;  // line 34
  L32:   stack_frame_type  same;  // line 37
         aload_1;
         invokestatic      Method findBestTarget:"(Lnet/minecraft/client/player/LocalPlayer;)Lnet/minecraft/world/entity/LivingEntity;";
         astore_2;
         var               2 target:"Lnet/minecraft/world/entity/LivingEntity;";
         aload_2;  // line 38
         putstatic         Field currentTarget:"Lnet/minecraft/world/entity/LivingEntity;";
         aload_2;  // line 39
         ifnonnull         L46;
         return;  // line 40
  L46:   stack_frame_type  append;  // line 43
           locals_map      class net/minecraft/world/entity/LivingEntity;
         aload_1;
         aload_2;
         invokestatic      Method smoothAimAt:"(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/entity/LivingEntity;)V";
         return;  // line 44
         endvar            0,1,2;
    LineTable:
         line   26:        0
         line   27:        5
         line   28:       16
         line   29:       20
         line   32:       21
         line   33:       27
         line   34:       31
         line   37:       32
         line   38:       37
         line   39:       41
         line   40:       45
         line   43:       46
         line   44:       51
  }

  private static Method findBestTarget:"(Lnet/minecraft/client/player/LocalPlayer;)Lnet/minecraft/world/entity/LivingEntity;"
    stack 7  locals 4
  {
         var               0 player:"Lnet/minecraft/client/player/LocalPlayer;";
         ldc2_w            double 9.0d;  // line 47
         dstore_1;
         var               1 maxRangeSq:D;
         aload_0;  // line 48
         fconst_1;
         invokevirtual     Method net/minecraft/client/player/LocalPlayer.getEyePosition:"(F)Lnet/minecraft/world/phys/Vec3;";
         astore_3;
         var               3 eyePos:"Lnet/minecraft/world/phys/Vec3;";
         aload_0;  // line 50
         invokevirtual     Method net/minecraft/client/player/LocalPlayer.level:"()Lnet/minecraft/world/level/Level;";
         ldc               class net/minecraft/world/entity/LivingEntity;
         aload_0;
         invokevirtual     Method net/minecraft/client/player/LocalPlayer.getBoundingBox:"()Lnet/minecraft/world/phys/AABB;";  // line 52
         ldc2_w            double 3.0d;
         invokevirtual     Method net/minecraft/world/phys/AABB.inflate:"(D)Lnet/minecraft/world/phys/AABB;";
         aload_0;
         aload_3;
         dload_1;
         invokedynamic     InvokeDynamic REF_invokeStatic:Method java/lang/invoke/LambdaMetafactory.metafactory:
                           "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;":
                           test:"(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/phys/Vec3;D)Ljava/util/function/Predicate;" {
                             MethodType "(Ljava/lang/Object;)Z",
                             MethodHandle REF_invokeStatic:Method AimbotController.lambda$findBestTarget$0:"(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/phys/Vec3;DLnet/minecraft/world/entity/LivingEntity;)Z",
                             MethodType "(Lnet/minecraft/world/entity/LivingEntity;)Z"
                           };
         invokevirtual     Method net/minecraft/world/level/Level.getEntitiesOfClass:"(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;";  // line 50
         invokeinterface   InterfaceMethod java/util/List.stream:"()Ljava/util/stream/Stream;", 1;  // line 54
         aload_0;
         invokedynamic     InvokeDynamic REF_invokeStatic:Method java/lang/invoke/LambdaMetafactory.metafactory:
                           "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;":
                           applyAsDouble:"(Lnet/minecraft/client/player/LocalPlayer;)Ljava/util/function/ToDoubleFunction;" {
                             MethodType "(Ljava/lang/Object;)D",
                             MethodHandle REF_invokeStatic:Method AimbotController.lambda$findBestTarget$1:"(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/entity/LivingEntity;)D",
                             MethodType "(Lnet/minecraft/world/entity/LivingEntity;)D"
                           };
         invokestatic      InterfaceMethod java/util/Comparator.comparingDouble:"(Ljava/util/function/ToDoubleFunction;)Ljava/util/Comparator;";  // line 55
         invokeinterface   InterfaceMethod java/util/stream/Stream.min:"(Ljava/util/Comparator;)Ljava/util/Optional;", 2;
         aconst_null;
         invokevirtual     Method java/util/Optional.orElse:"(Ljava/lang/Object;)Ljava/lang/Object;";  // line 56
         checkcast         class net/minecraft/world/entity/LivingEntity;
         areturn;  // line 50
         endvar            0,1,3;
    LineTable:
         line   47:        0
         line   48:        4
         line   50:       10
         line   52:       17
         line   50:       34
         line   54:       37
         line   55:       48
         line   56:       57
         line   50:       63
  }

  private static Method isValidTarget:"(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/phys/Vec3;D)Z"
    stack 4  locals 5
  {
         var               0 player:"Lnet/minecraft/client/player/LocalPlayer;";
         var               1 entity:"Lnet/minecraft/world/entity/LivingEntity;";
         var               2 eyePos:"Lnet/minecraft/world/phys/Vec3;";
         var               3 maxRangeSq:D;
         aload_1;  // line 60
         aload_0;
         if_acmpeq         L19;
         aload_1;
         invokevirtual     Method net/minecraft/world/entity/LivingEntity.isAlive:"()Z";
         ifeq              L19;
         aload_1;
         invokevirtual     Method net/minecraft/world/entity/LivingEntity.isSpectator:"()Z";
         ifeq              L21;
  L19:   stack_frame_type  same;  // line 61
         iconst_0;
         ireturn;
  L21:   stack_frame_type  same;  // line 66
         aload_1;
         aload_2;
         invokevirtual     Method net/minecraft/world/entity/LivingEntity.distanceToSqr:"(Lnet/minecraft/world/phys/Vec3;)D";
         dload_3;
         dcmpl;
         ifle              L33;
         iconst_0;  // line 67
         ireturn;
  L33:   stack_frame_type  same;  // line 69
         aload_0;
         aload_1;
         invokevirtual     Method net/minecraft/client/player/LocalPlayer.hasLineOfSight:"(Lnet/minecraft/world/entity/Entity;)Z";
         ireturn;
         endvar            0,1,2,3;
    LineTable:
         line   60:        0
         line   61:       19
         line   66:       21
         line   67:       31
         line   69:       33
  }

  private static Method smoothAimAt:"(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/entity/LivingEntity;)V"
    stack 7  locals 13
  {
         var               0 player:"Lnet/minecraft/client/player/LocalPlayer;";
         var               1 target:"Lnet/minecraft/world/entity/LivingEntity;";
         aload_0;  // line 73
         fconst_1;
         invokevirtual     Method net/minecraft/client/player/LocalPlayer.getEyePosition:"(F)Lnet/minecraft/world/phys/Vec3;";
         astore_2;
         var               2 eyePos:"Lnet/minecraft/world/phys/Vec3;";
         aload_1;  // line 74
         invokevirtual     Method net/minecraft/world/entity/LivingEntity.position:"()Lnet/minecraft/world/phys/Vec3;";
         dconst_0;
         aload_1;
         invokevirtual     Method net/minecraft/world/entity/LivingEntity.getBbHeight:"()F";
         f2d;
         ldc2_w            double 0.65d;
         dmul;
         dconst_0;
         invokevirtual     Method net/minecraft/world/phys/Vec3.add:"(DDD)Lnet/minecraft/world/phys/Vec3;";
         astore_3;
         var               3 targetPos:"Lnet/minecraft/world/phys/Vec3;";
         aload_3;  // line 75
         aload_2;
         invokevirtual     Method net/minecraft/world/phys/Vec3.subtract:"(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;";
         astore            4;
         var               4 delta:"Lnet/minecraft/world/phys/Vec3;";
         aload             4;  // line 77
         getfield          Field net/minecraft/world/phys/Vec3.x:"D";
         aload             4;
         getfield          Field net/minecraft/world/phys/Vec3.x:"D";
         dmul;
         aload             4;
         getfield          Field net/minecraft/world/phys/Vec3.z:"D";
         aload             4;
         getfield          Field net/minecraft/world/phys/Vec3.z:"D";
         dmul;
         dadd;
         invokestatic      Method java/lang/Math.sqrt:"(D)D";
         dstore            5;
         var               5 horizontalDist:D;
         aload             4;  // line 78
         getfield          Field net/minecraft/world/phys/Vec3.z:"D";
         aload             4;
         getfield          Field net/minecraft/world/phys/Vec3.x:"D";
         invokestatic      Method java/lang/Math.atan2:"(DD)D";
         invokestatic      Method java/lang/Math.toDegrees:"(D)D";
         ldc2_w            double 90.0d;
         dsub;
         d2f;
         fstore            7;
         var               7 desiredYaw:F;
         aload             4;  // line 79
         getfield          Field net/minecraft/world/phys/Vec3.y:"D";
         dload             5;
         invokestatic      Method java/lang/Math.atan2:"(DD)D";
         invokestatic      Method java/lang/Math.toDegrees:"(D)D";
         dneg;
         d2f;
         fstore            8;
         var               8 desiredPitch:F;
         fload             7;  // line 81
         aload_0;
         invokevirtual     Method net/minecraft/client/player/LocalPlayer.getYRot:"()F";
         fsub;
         invokestatic      Method net/minecraft/util/Mth.wrapDegrees:"(F)F";
         fstore            9;
         var               9 yawDiff:F;
         fload             8;  // line 82
         aload_0;
         invokevirtual     Method net/minecraft/client/player/LocalPlayer.getXRot:"()F";
         fsub;
         invokestatic      Method net/minecraft/util/Mth.wrapDegrees:"(F)F";
         fstore            10;
         var               10 pitchDiff:F;
         fload             9;  // line 84
         ldc               float -8.0f;
         ldc               float 8.0f;
         invokestatic      Method clamp:"(FFF)F";
         fstore            11;
         var               11 yawStep:F;
         fload             10;  // line 85
         ldc               float -8.0f;
         ldc               float 8.0f;
         invokestatic      Method clamp:"(FFF)F";
         fstore            12;
         var               12 pitchStep:F;
         aload_0;  // line 87
         aload_0;
         invokevirtual     Method net/minecraft/client/player/LocalPlayer.getYRot:"()F";
         fload             11;
         fadd;
         invokevirtual     Method net/minecraft/client/player/LocalPlayer.setYRot:"(F)V";
         aload_0;  // line 88
         aload_0;
         invokevirtual     Method net/minecraft/client/player/LocalPlayer.getXRot:"()F";
         fload             12;
         fadd;
         ldc               float -90.0f;
         ldc               float 90.0f;
         invokestatic      Method clamp:"(FFF)F";
         invokevirtual     Method net/minecraft/client/player/LocalPlayer.setXRot:"(F)V";
         return;  // line 89
         endvar            0,1,2,3,4,5,7,8,9,10,11,12;
    LineTable:
         line   73:        0
         line   74:        6
         line   75:       25
         line   77:       32
         line   78:       60
         line   79:       83
         line   81:      100
         line   82:      112
         line   84:      124
         line   85:      135
         line   87:      146
         line   88:      157
         line   89:      175
  }

  private static Method clamp:"(FFF)F"
    stack 3  locals 3
  {
         var               0 value:F;
         var               1 min:F;
         var               2 max:F;
         fload_1;  // line 92
         fload_2;
         fload_0;
         invokestatic      Method java/lang/Math.min:"(FF)F";
         invokestatic      Method java/lang/Math.max:"(FF)F";
         freturn;
         endvar            0,1,2;
    LineTable:
         line   92:        0
  }

  private static synthetic Method lambda$findBestTarget$1:"(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/entity/LivingEntity;)D"
    stack 2  locals 2
  {
         var               0 player:"Lnet/minecraft/client/player/LocalPlayer;";
         var               1 entity:"Lnet/minecraft/world/entity/LivingEntity;";
         aload_1;  // line 55
         aload_0;
         invokevirtual     Method net/minecraft/world/entity/LivingEntity.distanceToSqr:"(Lnet/minecraft/world/entity/Entity;)D";
         dreturn;
         endvar            0,1;
    LineTable:
         line   55:        0
  }

  private static synthetic Method lambda$findBestTarget$0:"(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/phys/Vec3;DLnet/minecraft/world/entity/LivingEntity;)Z"
    stack 5  locals 5
  {
         var               0 player:"Lnet/minecraft/client/player/LocalPlayer;";
         var               1 eyePos:"Lnet/minecraft/world/phys/Vec3;";
         var               2 maxRangeSq:D;
         var               4 entity:"Lnet/minecraft/world/entity/LivingEntity;";
         aload_0;  // line 53
         aload             4;
         aload_1;
         dload_2;
         invokestatic      Method isValidTarget:"(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/phys/Vec3;D)Z";
         ireturn;
         endvar            0,1,2,4;
    LineTable:
         line   53:        0
  }

  SourceFile               "AimbotController.java";

  InnerClass               public static final Lookup = class java/lang/invoke/MethodHandles$Lookup of class java/lang/invoke/MethodHandles;

  BootstrapMethod          REF_invokeStatic:java/lang/invoke/LambdaMetafactory.metafactory:
                           "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;";
                           { 
                             MethodType "(Ljava/lang/Object;)Z",
                             MethodHandle REF_invokeStatic:AimbotController.lambda$findBestTarget$0:"(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/phys/Vec3;DLnet/minecraft/world/entity/LivingEntity;)Z",
                             MethodType "(Lnet/minecraft/world/entity/LivingEntity;)Z"
                           }

  BootstrapMethod          REF_invokeStatic:java/lang/invoke/LambdaMetafactory.metafactory:
                           "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;";
                           { 
                             MethodType "(Ljava/lang/Object;)D",
                             MethodHandle REF_invokeStatic:AimbotController.lambda$findBestTarget$1:"(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/entity/LivingEntity;)D",
                             MethodType "(Lnet/minecraft/world/entity/LivingEntity;)D"
                           }
} // end Class com/combatassist/combat/AimbotController
