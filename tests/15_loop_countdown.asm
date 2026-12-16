# Edge case: a loop built from sync and cue counts down 3, 2, 1.
patch $t0,3
patch $t1,1
loop:
announce $t0
sync $t0,$t1,done
trim $t0,$t0,$t1
cue loop
done:
close
