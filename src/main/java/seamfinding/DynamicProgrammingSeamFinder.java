package seamfinding;

import seamfinding.energy.EnergyFunction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Dynamic programming implementation of the {@link SeamFinder} interface.
 *
 * @see SeamFinder
 */
public class DynamicProgrammingSeamFinder implements SeamFinder {

    @Override
    public List<Integer> findHorizontal(Picture picture, EnergyFunction f) {
        double[][] dp = InitializationOfDp(picture, f);
        List<Integer> result = new ArrayList<>(picture.width());
        int yIndex = findLeastEnergyIndex(dp, picture);
        result.add(yIndex);
        return findTheRoute(yIndex,dp, picture,result);
    }


    private double[][] InitializationOfDp(Picture picture, EnergyFunction f){
        double[][] dp = new double[picture.width()][picture.height()];
        for(int i = 0; i< picture.height(); i++){
            dp[0][i] = f.apply(picture, 0, i);
        }
        for(int i = 1; i< picture.width(); i++){
            for(int j = 0; j < picture.height(); j++){
                if(dp[i][j] == 0){
                    dp[i][j] = Double.POSITIVE_INFINITY;
                }
                for(int z = j - 1; z <= j + 1; z++){
                    if(z >= 0 && z < picture.height()){
                        dp[i][j] = Math.min(dp[i][j], dp[i - 1][z]);
                    }
                }
                dp[i][j] += f.apply(picture, i, j);
            }
        }
        return dp;
    }

    private int findLeastEnergyIndex(double[][] dp, Picture picture){
        double minEnergy = Double.POSITIVE_INFINITY;
        int yIndex = 0;
        for(int i = 0; i< picture.height(); i++){
            if(minEnergy > dp[picture.width() - 1][i]){
                minEnergy = dp[picture.width() - 1][i];
                yIndex = i;
            }
        }
        return yIndex;
    }

    private List<Integer> findTheRoute(int yIndex,double[][] dp, Picture picture,List<Integer> result){
        for(int i = picture.width() - 2; i >= 0; i--){
            double minEnergy = Double.POSITIVE_INFINITY;
            int bestY = yIndex;
            for(int z = yIndex - 1; z <= yIndex + 1; z++){
                if(z >= 0 && z < picture.height()){
                    if(minEnergy > dp[i][z]){
                        minEnergy = dp[i][z];
                        bestY = z;
                    }
                }
            }
            yIndex = bestY;
            result.add(yIndex);
        }
        Collections.reverse(result);
        return result;
    }
}
