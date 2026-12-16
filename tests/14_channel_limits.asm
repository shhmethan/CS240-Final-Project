# Edge case: the lowest and highest channel and gain values are accepted.
patch $t0,0
gain $t0,0
patch $t1,7
gain $t1,100
mute $t1,1
mute $t1,0
close
