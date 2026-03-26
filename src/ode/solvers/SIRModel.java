package ode.solvers;
public class SIRModel {
//PARAMETERS
		double k= 2.5;   
        double gamma= 1.5;   
        double miu= 0.001;
//VARIABLES		(if summed MUST be 0)
		double S = 0.999;
        double I = 0.001;
        double R = 0.0;
		
		int n= 100; //iterations
		double[] Sovertime= new double[n];
		double[] Iovertime= new double[n];
		double[] Rovertime= new double[n];
		
		for(int i=0; i<n; i++)
		{
			double Snow= -k*S*I + miu*(1-S);
			double Inow = k*S*I - (gamma+miu)*I;
			double Rnow = gamma*I - miu*R;

			Sovertime[i]= Snow;
			Iovertime[i]= Inow;
			Rovertime[i]= Rnow;
		}
}