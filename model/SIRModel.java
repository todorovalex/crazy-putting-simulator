package model;
public class SIRModel implements Model{
//PARAMETERS from the range they said to use in the manual
		double k= 2.5;   
        double gamma= 1.5;   
        double miu= 0.001;

        public SIRModel(double k, double gamma, double miu) 
        {
            this.k= k;
            this.gamma= gamma;
            this.miu=miu;
        }
		
		@Override
        public double[] evaluate(double t, double[] y) 
		{
            double S= y[0];
            double I= y[1];
            double R= y[2];

			double S_prim= -k*S*I + miu*(1-S);
			double I_prim= k*S*I - (gamma+miu)*I;
			double R_prim= gamma*I - miu*R;

            return new double[]{S_prim, I_prim, R_prim};
		}

        public static void main(String[] args) {
            SIRModel model= new SIRModel(2.5, 1.5, 0.001);
            double[] variables= {0.999, 0.001, 0.0};
            double t= 0.0;
			int n= 10; //steps like in the old for

        	for (int i=0; i<n; i++) 
			{
            	System.out.println("t=" + t + ";   S=" + variables[0] + ";   I=" + variables[1] + ";   R=" + variables[2]);
            	double[] derivatives= model.evaluate(t, variables);
            	double h= 0.1;
            	variables[0]+= h*derivatives[0];
            	variables[1]+= h*derivatives[1];
            	variables[2]+= h*derivatives[2];
            	t+= h;
        	}
        }
}