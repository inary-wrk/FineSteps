package dev.inary.finesteps;
public class Check {
    public static void main(String[] args) {
        for(int n=2;n<=4;n++) for(int max:new int[]{15,25,30,100}) {
            for(int p=n;p<=max*n;p++) {
                int i=Steps.ceiling(p,n), f=i*n-p;
                assert i>=1 && i<=max && f>=0 && f<n;
                assert Steps.next(i,f,n,max,1)==Math.min(p+1,max*n);
                assert Steps.next(i,f,n,max,-1)==Math.max(p-1,n);
                assert Steps.gain(-3,-6,f,n)<=0;
            }
        }
        assert Steps.gain(-4,-8,1,2)==-2;
        assert Float.isNaN(Steps.gain(0,Float.NEGATIVE_INFINITY,1,2));
        assert Float.isNaN(Steps.gain(-2,-1,1,2));
    }
}
