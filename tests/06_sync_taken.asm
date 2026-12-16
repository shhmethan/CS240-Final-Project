patch $t0,5
patch $t1,5
sync $t0,$t1,success
patch $t2,0
cue done
success:
patch $t2,1
announce $t2
done:
close
