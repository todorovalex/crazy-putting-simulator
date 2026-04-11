package testsystems.ode.systems;
public class SIRModel implements ODESystem{
//PARAMETERS 
		private final double k;   
        private final double gamma;   
        private final double miu;

        public SIRModel(double k, double gamma, double miu) 
        {
            this.k= k;
            this.gamma= gamma;
            this.miu=miu;
        }
		
		@Override
        public double[] computeDerivatives(double[] y) 
		{
            double S= y[0];
            double I= y[1];
            double R= y[2];

			double S_prim= -k*S*I + miu*(1-S);
			double I_prim= k*S*I - (gamma+miu)*I;
			double R_prim= gamma*I - miu*R;

            return new double[]{S_prim, I_prim, R_prim};
		}

}