import java.util.*;
public class game {
         static String a[][]=new String[7][7];
         static int cot[][]=new int[7][7];
         static int owner[][]=new int[7][7];
         static int movesByPlayer1=0;
         static int movesByPlayer2=0;

      static void player1(int n,int m) //inialtization play 1

     {
        if(a[n][m]==null)
            a[n][m]="R1";
        else
        {
            char c=a[n][m].charAt(1);
            int d=(int)c-48;
            d=d+1;
            a[n][m]="R"+""+d;

        }
        owner[n][m]=1;
     }
       static void player2(int n,int m) //intialization play 2

     {
        if(a[n][m]==null)
            a[n][m]="G1";
        else
        {
            char c=a[n][m].charAt(1);
            int d=(int)c-48;
            d=d+1;
            a[n][m]="G"+""+d;

        }
        owner[n][m]=2;
     }
     static void g1( int i, int j) //explosion1
     {
        char c=a[i][j].charAt(1);
        int d=(int)c-48;
        if(d==cot[i][j])
        {       a[i][j]=null;
                owner[i][j]=0;
                            if(i-1>=0 && j-1>=0)
                {     player1(i-1,j-1); g1(i-1,j-1);}
                if(i-1>=0)
                 {    player1(i-1,j); g1(i-1,j);}
                if(i-1>=0&&j+1<7)
                  {   player1(i-1,j+1); g1(i-1,j+1);}
                if(j-1>=0)
                  {   player1(i,j-1);g1(i,j-1);}
                if(j+1<7)
                 {    player1(i,j+1);g1(i,j+1);}
                if(i+1<7&&j-1>=0)
                 {     player1(i+1,j-1); g1(i+1,j-1);}
                if(i+1<7)
                 {    player1(i+1,j); g1(i+1,j);}
                if(i+1<7 && j+1<7)
                 {    player1(i+1,j+1);g1(i+1,j+1);}
        }
     }
          static void g2( int i, int j) //explosion2
     {
        char c=a[i][j].charAt(1);
        int d=(int)c-48;
        if(d==cot[i][j])
        {         a[i][j]=null;
                     owner[i][j]=0;
                            if(i-1>=0 && j-1>=0)
                  {   player2(i-1,j-1);   g2(i-1,j-1);}
                if(i-1>=0)
                   {  player2(i-1,j); g2(i-1,j);}
                if(i-1>=0&&j+1<7)
                  {   player2(i-1,j+1); g2(i-1,j+1);}
                if(j-1>=0)
                  {   player2(i,j-1); g2(i,j-1);}
                if(j+1<7)
                  {   player2(i,j+1);  g2(i,j+1);}
                if(i+1<7&&j-1>=0)
                  {   player2(i+1,j-1); g2(i+1,j-1);}
                if(i+1<7)
                  {   player2(i+1,j);   g2(i+1,j);}
                if(i+1<7 && j+1<7)
                  {   player2(i+1,j+1); g2(i+1,j+1);}
        }
     }
        static boolean makeMove(int r, int c, int player) {

        if (owner[r][c] != 0 && owner[r][c] != player) {
            System.out.println("Invalid Move!");
            return false;
        }

        if(player ==1)
        {
            player1(r,c); g1(r,c);
 movesByPlayer1++;
        }
        if(player==2)
        {
            player2(r,c);g2(r,c);
 movesByPlayer2++;
        }



        return true;
    }
     static int gmowner()
     {
 if(movesByPlayer1==0 || movesByPlayer2==0)
            return -1;
        int p=0,e=0;

          for(int i=0;i<7;i++)
       {
        for(int j=0;j<7;j++)
        {
           if(owner[i][j]==1)
            p++;
        if(owner[i][j]==2)
            e++;
        }

       }
       if(p==0)
        return 2;
      else if(e==0)
        return 1;
    else
        return -1;
     }

   
     static void initCriticalMass()
     {
        for(int i=0;i<7;i++)
        {
            for(int j=0;j<7;j++)
            { int g=0;
                if(i-1>=0 && j-1>=0)
                    g=g+1;
                if(i-1>=0)
                    g=g+1;
                if(i-1>=0&&j+1<7)
                    g=g+1;
                if(j-1>=0)
                    g=g+1;
                if(j+1<7)
                    g=g+1;
                if(i+1<7&&j-1>=0)
                    g=g+1;
                if(i+1<7)
                    g=g+1;
                if(i+1<7 && j+1<7)
                    g=g+1;
                cot[i][j]=g;
            }
        }
     }

    
}
