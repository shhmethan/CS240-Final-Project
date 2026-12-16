# Assembler error: a negative gain is caught before the program runs
# (gain takes an unsigned immediate).
patch $t0,1
gain $t0,-1
close
