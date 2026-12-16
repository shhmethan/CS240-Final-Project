patch $t0,5
patch $t1,6
sync $t0,$t1,not_taken
patch $t2,1
announce $t2
cue done
not_taken:
patch $t2,2
announce $t2
done:
close
