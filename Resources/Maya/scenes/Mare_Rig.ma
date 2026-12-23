//Maya ASCII 2024 scene
//Name: Mare_Rig.ma
//Last modified: Tue, Dec 22, 2026 11:02:56 AM
//Codeset: 1252
requires maya "2024";
currentUnit -l centimeter -a degree -t 20fps;
fileInfo "application" "maya";
fileInfo "product" "Maya 2024";
fileInfo "version" "2024";
fileInfo "cutIdentifier" "202607291313-3616f93589";
fileInfo "osv" "Windows 11 Pro v2009 (Build: 26300)";
fileInfo "UUID" "0FD6AC85-4F81-EC69-0BE4-CA859B9EBC14";
createNode transform -s -n "persp";
	rename -uid "5D5DB1F3-491C-A395-A0D6-3D8C0BD0858E";
	setAttr ".v" no;
	setAttr ".t" -type "double3" 46 34 -58 ;
	setAttr ".r" -type "double3" 166.19334775515711 38.904138455404187 -180 ;
	setAttr ".rp" -type "double3" 0 0 -1.0658141036401503e-14 ;
	setAttr ".rpt" -type "double3" -6.6580879215765926e-15 -4.9935659411824524e-15 4.0000531148249039e-15 ;
createNode camera -s -n "perspShape" -p "persp";
	rename -uid "A964D41B-490E-47AA-C64C-14A9564E9382";
	setAttr -k off ".v" no;
	setAttr ".fl" 34.999999999999979;
	setAttr ".coi" 75.425459892532302;
	setAttr ".imn" -type "string" "persp";
	setAttr ".den" -type "string" "persp_depth";
	setAttr ".man" -type "string" "persp_mask";
	setAttr ".tp" -type "double3" 0 16 -1 ;
	setAttr ".hc" -type "string" "viewSet -p %camera";
createNode transform -s -n "top";
	rename -uid "611CEF43-4CBE-4145-136E-B7BBD16DD533";
	setAttr ".v" no;
	setAttr ".t" -type "double3" 0 1000.1 0 ;
	setAttr ".r" -type "double3" -90 0 0 ;
createNode camera -s -n "topShape" -p "top";
	rename -uid "14BC2B15-4771-030A-FA87-3697A08885A1";
	setAttr -k off ".v" no;
	setAttr ".rnd" no;
	setAttr ".coi" 1000.1;
	setAttr ".ow" 30;
	setAttr ".imn" -type "string" "top";
	setAttr ".den" -type "string" "top_depth";
	setAttr ".man" -type "string" "top_mask";
	setAttr ".hc" -type "string" "viewSet -t %camera";
	setAttr ".o" yes;
createNode transform -s -n "front";
	rename -uid "A8D9CCA6-4DB3-29B6-2F1A-6DA9F2D08CA3";
	setAttr ".v" no;
	setAttr ".t" -type "double3" 0 0 1000.1 ;
createNode camera -s -n "frontShape" -p "front";
	rename -uid "FC9FFD75-4BC0-13D2-009D-C1975CA1DECA";
	setAttr -k off ".v" no;
	setAttr ".rnd" no;
	setAttr ".coi" 1000.1;
	setAttr ".ow" 30;
	setAttr ".imn" -type "string" "front";
	setAttr ".den" -type "string" "front_depth";
	setAttr ".man" -type "string" "front_mask";
	setAttr ".hc" -type "string" "viewSet -f %camera";
	setAttr ".o" yes;
createNode transform -s -n "side";
	rename -uid "7783D030-47B8-8879-A82B-A7B5E905D6B4";
	setAttr ".v" no;
	setAttr ".t" -type "double3" 1000.1 0 0 ;
	setAttr ".r" -type "double3" 0 90 0 ;
createNode camera -s -n "sideShape" -p "side";
	rename -uid "3DCEB1A2-4D70-7333-31C5-F8A998CA9FEF";
	setAttr -k off ".v" no;
	setAttr ".rnd" no;
	setAttr ".coi" 1000.1;
	setAttr ".ow" 30;
	setAttr ".imn" -type "string" "side";
	setAttr ".den" -type "string" "side_depth";
	setAttr ".man" -type "string" "side_mask";
	setAttr ".hc" -type "string" "viewSet -s %camera";
	setAttr ".o" yes;
createNode transform -n "Mare_Rig";
	rename -uid "00EEABB9-461D-07AB-521E-4AB6B860EB50";
	addAttr -ci true -sn "mareRigVersion" -ln "mareRigVersion" -dt "string";
	setAttr -l on ".mareRigVersion" -type "string" "2";
createNode transform -n "Skeleton" -p "Mare_Rig";
	rename -uid "4FB19665-4072-0AEF-EC60-8EADBFCC9BEE";
createNode joint -n "Root" -p "Skeleton";
	rename -uid "77D3F1CB-4615-0A99-F34A-A29DBD9D70E4";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Root";
	setAttr -l on ".bbRest" -type "double3" 0 0 2 ;
	setAttr -l on ".bbRest";
createNode joint -n "Body" -p "Root";
	rename -uid "097D905E-4039-E083-909C-2982FCEAF52E";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Body";
	setAttr -l on ".bbRest" -type "double3" 0 14 -2 ;
	setAttr -l on ".bbRest";
createNode transform -n "Body_mesh00" -p "Body";
	rename -uid "D715667F-4747-E4AA-817D-159C1B82E6A6";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape1" -p "Body_mesh00";
	rename -uid "55A30FB0-4095-542E-198A-A4B79E43238F";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.00012207031 0.89050293
		 0.00012207031 0.83605957 0.10925293 0.83605957 0.10925293 0.89050293 0.17199707 0.89050293
		 0.17199707 0.83605957 0.28112793 0.83605957 0.28112793 0.89050293 0.17175293 0.89074707
		 0.17175293 0.99987793 0.10949707 0.99987793 0.10949707 0.89074707 0.23425293 0.99987793
		 0.23425293 0.89074707 0.17199707 0.89074707 0.17199707 0.99987793 0.28137207 0.89050293
		 0.28137207 0.83605957 0.34362793 0.83605957 0.34362793 0.89050293 0.10949707 0.89050293
		 0.10949707 0.83605957 0.17175293 0.83605957 0.17175293 0.89050293;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  4 4 8 4 -3 8 4 -3 -6 4 4 -6 -4 4 -6 -4 -3 -6
		 -4 -3 8 -4 4 8;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "BodyAccessory" -p "Body";
	rename -uid "FF2A84B2-403F-AEBE-3EBC-8A83060E34B8";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "BodyAccessory";
	setAttr -l on ".bbRest";
createNode joint -n "Back" -p "BodyAccessory";
	rename -uid "207A9ABA-44AE-7420-BB64-6F896F0F03F0";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Back";
	setAttr -l on ".bbRest";
createNode joint -n "Wings" -p "Back";
	rename -uid "584646D8-486B-5BAD-0060-478700C4A5F8";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Wings";
	setAttr -l on ".bbRest" -type "double3" 0 2 0 ;
	setAttr -l on ".bbRest";
createNode joint -n "Opend" -p "Wings";
	rename -uid "0CA282CD-4974-B152-87C0-838BF0EDB616";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Opend";
	setAttr -l on ".bbRest" -type "double3" 4 1 1 ;
	setAttr -l on ".bbRest";
createNode joint -n "ROpendWing" -p "Opend";
	rename -uid "F7A92850-40F0-2064-30A3-86B584E8A16F";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "ROpendWing";
	setAttr -l on ".bbRest";
createNode transform -n "ROpendWing_mesh00" -p "ROpendWing";
	rename -uid "49990C6A-4CFA-A0C4-CDCA-CA8008DF5D85";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape2" -p "ROpendWing_mesh00";
	rename -uid "3A91B1DA-4C63-F281-CE8E-C08117D8035A";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.45324707 0.75769043
		 0.45324707 0.74230957 0.47644043 0.74230957 0.47644043 0.75769043 0.54699707 0.75769043
		 0.54699707 0.74230957 0.57019043 0.74230957 0.57019043 0.75769043 0.54675293 0.75793457
		 0.54675293 0.78112793 0.47668457 0.78112793 0.47668457 0.75793457 0.61706543 0.78112793
		 0.61706543 0.75793457 0.54699707 0.75793457 0.54699707 0.78112793 0.57043457 0.75769043
		 0.57043457 0.74230957 0.64050293 0.74230957 0.64050293 0.75769043 0.47668457 0.75769043
		 0.47668457 0.74230957 0.54675293 0.74230957 0.54675293 0.75769043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  8.030702591 1.20832515 -1.061319828 8.20501423 -0.78406423 -1.061319828
		 7.81492519 -0.81819254 -4.035654545 7.64061403 1.17419684 -4.035654545 -1.24843526 0.39650583 -2.86091876
		 -1.07412374 -1.59588361 -2.86091876 -0.68403524 -1.5617553 0.11341591 -0.8583467 0.43063414 0.11341591;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "ROpendWing_mesh01" -p "ROpendWing";
	rename -uid "641F29A3-421F-BBB5-1BBA-4E97003CB8CF";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape3" -p "ROpendWing_mesh01";
	rename -uid "417D96D2-4729-B06E-EB1F-1ABEC4CC0D23";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.46105957 0.75769043
		 0.46105957 0.74230957 0.48425293 0.74230957 0.48425293 0.75769043 0.53918457 0.75769043
		 0.53918457 0.74230957 0.56237793 0.74230957 0.56237793 0.75769043 0.53894043 0.75793457
		 0.53894043 0.78112793 0.48449707 0.78112793 0.48449707 0.75793457 0.59362793 0.78112793
		 0.59362793 0.75793457 0.53918457 0.75793457 0.53918457 0.78112793 0.56262207 0.75769043
		 0.56262207 0.74230957 0.61706543 0.74230957 0.61706543 0.75769043 0.48449707 0.75769043
		 0.48449707 0.74230957 0.53894043 0.74230957 0.53894043 0.75769043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  5.84643459 1.017226458 2 6.020746231 -0.97516286 2
		 6.020746231 -0.97516286 -1 5.84643459 1.017226458 -1 -1.12692833 0.40713629 -1 -0.95261681 -1.58525312 -1
		 -0.95261681 -1.58525312 2 -1.12692833 0.40713629 2;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "ROpendWing_mesh02" -p "ROpendWing";
	rename -uid "A69B0B15-422A-67DC-B0FD-419190A0B7EF";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape4" -p "ROpendWing_mesh02";
	rename -uid "73C95B62-4D98-CB5C-E11F-F8B1A5F4965D";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.47668457 0.75769043
		 0.47668457 0.74230957 0.49987793 0.74230957 0.49987793 0.75769043 0.53918457 0.75769043
		 0.53918457 0.74230957 0.56237793 0.74230957 0.56237793 0.75769043 0.53894043 0.75793457
		 0.53894043 0.78112793 0.50012207 0.78112793 0.50012207 0.75793457 0.57800293 0.78112793
		 0.57800293 0.75793457 0.53918457 0.75793457 0.53918457 0.78112793 0.56262207 0.75769043
		 0.56262207 0.74230957 0.60144043 0.74230957 0.60144043 0.75769043 0.50012207 0.75769043
		 0.50012207 0.74230957 0.53894043 0.74230957 0.53894043 0.75769043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  3.070494413 0.77436322 5.11025715 3.24480581 -1.21802616 5.11025715
		 4.14349031 -1.13940144 2.24910617 3.96917892 0.85298795 2.24910617 -0.78125983 0.43737838 0.74557728
		 -0.60694838 -1.55501103 0.74557728 -1.505633 -1.63363576 3.60672808 -1.6799444 0.35875365 3.60672808;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "ROpendWing01" -p "ROpendWing";
	rename -uid "5FC98BF0-4BCA-BC8B-799F-878059B54092";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "ROpendWing01";
	setAttr -l on ".bbRest" -type "double3" 6 0 0 ;
	setAttr -l on ".bbRest";
createNode transform -n "ROpendWing01_mesh00" -p "ROpendWing01";
	rename -uid "0C1C52A3-4321-FAB9-A706-DB92ACA6C37C";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape5" -p "ROpendWing01_mesh00";
	rename -uid "653F0163-417A-8F6D-E45A-FD9D75BB26F1";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.46105957 0.75769043
		 0.46105957 0.75012207 0.47644043 0.75012207 0.47644043 0.75769043 0.53137207 0.75769043
		 0.53137207 0.75012207 0.54675293 0.75012207 0.54675293 0.75769043 0.53112793 0.75793457
		 0.53112793 0.77331543 0.47668457 0.77331543 0.47668457 0.75793457 0.58581543 0.77331543
		 0.58581543 0.75793457 0.53137207 0.75793457 0.53137207 0.77331543 0.54699707 0.75769043
		 0.54699707 0.75012207 0.60144043 0.75012207 0.60144043 0.75769043 0.47668457 0.75769043
		 0.47668457 0.75012207 0.53112793 0.75012207 0.53112793 0.75769043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  8.20352268 1.3419739 -1.80026746 8.29067898 0.34577921 -1.80026746
		 7.96560478 0.31733894 -4.27887964 7.87844896 1.31353366 -4.27887964 0.96474427 0.70866287 -3.36519623
		 1.051900029 -0.28753185 -3.36519623 1.37697375 -0.25909159 -0.8865841 1.28981805 0.73710316 -0.8865841;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "ROpendWing01_mesh01" -p "ROpendWing01";
	rename -uid "C9EA048B-46C2-B0F3-A33A-21987E365254";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape6" -p "ROpendWing01_mesh01";
	rename -uid "F490AFA1-458E-DBB1-5149-96B67F5B5745";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.4765625 0.75390625
		 0.4765625 0.74609375 0.4609375 0.74609375 0.4609375 0.75390625 0.4765625 0.75390625
		 0.4765625 0.74609375 0.4609375 0.74609375 0.4609375 0.75390625 0.4765625 0.7578125
		 0.4765625 0.78125 0.546875 0.78125 0.546875 0.7578125 0.546875 0.78125 0.546875 0.7578125
		 0.6171875 0.7578125 0.6171875 0.78125 0.640625 0.7578125 0.640625 0.7421875 0.5546875
		 0.7421875 0.5546875 0.7578125 0.5546875 0.75390625 0.5546875 0.74609375 0.4765625
		 0.74609375 0.4765625 0.75390625;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  8.98318386 1.58516276 0.5 9.070339203 0.58896798 0.5
		 9.070339203 0.58896798 -2 8.98318386 1.58516276 -2 -0.97876352 0.71360534 -2 -0.89160782 -0.28258944 -2
		 -0.89160782 -0.28258944 0.5 -0.97876352 0.71360534 0.5;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "ROpendWing01_mesh02" -p "ROpendWing01";
	rename -uid "92369799-41C4-FB58-370B-29930A7F85F3";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape7" -p "ROpendWing01_mesh02";
	rename -uid "295E7D0E-4A6B-BDE4-0538-B48C0710BF60";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.5703125 0.7578125
		 0.5703125 0.75 0.5546875 0.75 0.5546875 0.7578125 0.4765625 0.7578125 0.4765625 0.75
		 0.4609375 0.75 0.4609375 0.7578125 0.4765625 0.7578125 0.4765625 0.78125 0.546875
		 0.78125 0.546875 0.7578125 0.546875 0.78125 0.546875 0.7578125 0.6171875 0.7578125
		 0.6171875 0.78125 0.63671875 0.75 0.63671875 0.7421875 0.55859375 0.7421875 0.55859375
		 0.75 0.5546875 0.7578125 0.5546875 0.75 0.4765625 0.75 0.4765625 0.7578125;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  6.71143579 1.5613879 3.6619029 6.79859161 0.56519318 3.6619029
		 7.12366533 0.59363341 1.18329084 7.036509514 1.58982813 1.18329084 -2.84021139 0.72572702 -0.12197106
		 -2.75305581 -0.2704677 -0.12197106 -3.07812953 -0.29890797 2.35664105 -3.16528511 0.69728678 2.35664105;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "ROpendWing01_mesh03" -p "ROpendWing01";
	rename -uid "0E34D268-4682-958A-D5F7-1C962B482BD5";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape8" -p "ROpendWing01_mesh03";
	rename -uid "8421BAA4-41AD-4552-1163-32AC6B9DDB2B";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.46105957 0.75769043
		 0.46105957 0.75012207 0.47644043 0.75012207 0.47644043 0.75769043 0.51574707 0.75769043
		 0.51574707 0.75012207 0.53112793 0.75012207 0.53112793 0.75769043 0.51550293 0.75793457
		 0.51550293 0.77331543 0.47668457 0.77331543 0.47668457 0.75793457 0.55456543 0.77331543
		 0.55456543 0.75793457 0.51574707 0.75793457 0.51574707 0.77331543 0.53137207 0.75769043
		 0.53137207 0.75012207 0.57019043 0.75012207 0.57019043 0.75769043 0.47668457 0.75769043
		 0.47668457 0.75012207 0.51550293 0.75012207 0.51550293 0.75769043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  1.47968066 1.10366869 5.48416471 1.56683636 0.10747389 5.48416471
		 2.21142173 0.16386782 3.069350243 2.12426615 1.16006255 3.069350243 -2.68698478 0.73913264 1.77525508
		 -2.5998292 -0.25706211 1.77525508 -3.24441457 -0.31345603 4.19006968 -3.33157039 0.68273872 4.19006968;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "LOpendWing" -p "Opend";
	rename -uid "72DE6F06-4A1D-45F0-4B8A-3B932E26B727";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "LOpendWing";
	setAttr -l on ".bbRest" -type "double3" -8 0 0 ;
	setAttr -l on ".bbRest";
createNode transform -n "LOpendWing_mesh00" -p "LOpendWing";
	rename -uid "849FB7BB-4C1F-7BEC-F179-7D8E18D9A64E";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape9" -p "LOpendWing_mesh00";
	rename -uid "E1ABE290-4C64-D762-08C5-21B3F92D63B1";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.45324707 0.75769043
		 0.45324707 0.74230957 0.47644043 0.74230957 0.47644043 0.75769043 0.54699707 0.75769043
		 0.54699707 0.74230957 0.57019043 0.74230957 0.57019043 0.75769043 0.54675293 0.75793457
		 0.54675293 0.78112793 0.47668457 0.78112793 0.47668457 0.75793457 0.61706543 0.78112793
		 0.61706543 0.75793457 0.54699707 0.75793457 0.54699707 0.78112793 0.57043457 0.75769043
		 0.57043457 0.74230957 0.64050293 0.74230957 0.64050293 0.75769043 0.47668457 0.75769043
		 0.47668457 0.74230957 0.54675293 0.74230957 0.54675293 0.75769043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  0.8583467 0.43063414 0.11341591 0.68403524 -1.5617553 0.11341591
		 1.07412374 -1.59588361 -2.86091876 1.24843526 0.39650583 -2.86091876 -7.64061403 1.17419684 -4.035654545
		 -7.81492519 -0.81819254 -4.035654545 -8.20501423 -0.78406423 -1.061319828 -8.030702591 1.20832515 -1.061319828;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "LOpendWing_mesh01" -p "LOpendWing";
	rename -uid "1403F1E2-4A91-AE9C-C978-5F9AF1A9B296";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape10" -p "LOpendWing_mesh01";
	rename -uid "9A5CD63D-4654-B85F-A739-A29FAE2D6770";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.46105957 0.75769043
		 0.46105957 0.74230957 0.48425293 0.74230957 0.48425293 0.75769043 0.53918457 0.75769043
		 0.53918457 0.74230957 0.56237793 0.74230957 0.56237793 0.75769043 0.53894043 0.75793457
		 0.53894043 0.78112793 0.48449707 0.78112793 0.48449707 0.75793457 0.59362793 0.78112793
		 0.59362793 0.75793457 0.53918457 0.75793457 0.53918457 0.78112793 0.56262207 0.75769043
		 0.56262207 0.74230957 0.61706543 0.74230957 0.61706543 0.75769043 0.48449707 0.75769043
		 0.48449707 0.74230957 0.53894043 0.74230957 0.53894043 0.75769043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  1.12692833 0.40713629 2 0.95261681 -1.58525312 2
		 0.95261681 -1.58525312 -1 1.12692833 0.40713629 -1 -5.84643459 1.017226458 -1 -6.020746231 -0.97516286 -1
		 -6.020746231 -0.97516286 2 -5.84643459 1.017226458 2;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "LOpendWing_mesh02" -p "LOpendWing";
	rename -uid "4C9BD86C-4117-B07B-91FA-A792817B9940";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape11" -p "LOpendWing_mesh02";
	rename -uid "81297213-4A38-77D4-DD76-2F86FE1EAE40";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.47668457 0.75769043
		 0.47668457 0.74230957 0.49987793 0.74230957 0.49987793 0.75769043 0.53918457 0.75769043
		 0.53918457 0.74230957 0.56237793 0.74230957 0.56237793 0.75769043 0.53894043 0.75793457
		 0.53894043 0.78112793 0.50012207 0.78112793 0.50012207 0.75793457 0.57800293 0.78112793
		 0.57800293 0.75793457 0.53918457 0.75793457 0.53918457 0.78112793 0.56262207 0.75769043
		 0.56262207 0.74230957 0.60144043 0.74230957 0.60144043 0.75769043 0.50012207 0.75769043
		 0.50012207 0.74230957 0.53894043 0.74230957 0.53894043 0.75769043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  1.6799444 0.35875365 3.60672808 1.505633 -1.63363576 3.60672808
		 0.60694838 -1.55501103 0.74557728 0.78125983 0.43737838 0.74557728 -3.96917892 0.85298795 2.24910617
		 -4.14349031 -1.13940144 2.24910617 -3.24480581 -1.21802616 5.11025715 -3.070494413 0.77436322 5.11025715;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "LOpendWing01" -p "LOpendWing";
	rename -uid "45A49B1F-44A0-C2DD-630E-FB8D42276479";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "LOpendWing01";
	setAttr -l on ".bbRest" -type "double3" -5 0 0 ;
	setAttr -l on ".bbRest";
createNode transform -n "LOpendWing01_mesh00" -p "LOpendWing01";
	rename -uid "4E314F5E-4F5B-A56D-60A6-F4BBC4853402";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape12" -p "LOpendWing01_mesh00";
	rename -uid "31485E19-4481-53D3-6052-4A861EFD7DEC";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.46105957 0.75769043
		 0.46105957 0.75012207 0.47644043 0.75012207 0.47644043 0.75769043 0.53137207 0.75769043
		 0.53137207 0.75012207 0.54675293 0.75012207 0.54675293 0.75769043 0.53112793 0.75793457
		 0.53112793 0.77331543 0.47668457 0.77331543 0.47668457 0.75793457 0.58581543 0.77331543
		 0.58581543 0.75793457 0.53137207 0.75793457 0.53137207 0.77331543 0.54699707 0.75769043
		 0.54699707 0.75012207 0.60144043 0.75012207 0.60144043 0.75769043 0.47668457 0.75769043
		 0.47668457 0.75012207 0.53112793 0.75012207 0.53112793 0.75769043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -2.28981805 0.73710316 -0.8865841 -2.37697387 -0.25909159 -0.8865841
		 -2.051900148 -0.28753185 -3.36519623 -1.96474433 0.70866287 -3.36519623 -8.87844944 1.31353366 -4.27887964
		 -8.96560478 0.31733894 -4.27887964 -9.29067898 0.34577921 -1.80026746 -9.20352268 1.3419739 -1.80026746;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "LOpendWing01_mesh01" -p "LOpendWing01";
	rename -uid "1F3A3923-44E4-021C-FA4E-7784457D431C";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape13" -p "LOpendWing01_mesh01";
	rename -uid "925C6FA7-4560-50F8-6AD5-8F8CAF57D8A3";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.4609375 0.75390625
		 0.4609375 0.74609375 0.4765625 0.74609375 0.4765625 0.75390625 0.4609375 0.75390625
		 0.4609375 0.74609375 0.4765625 0.74609375 0.4765625 0.75390625 0.546875 0.7578125
		 0.546875 0.78125 0.4765625 0.78125 0.4765625 0.7578125 0.6171875 0.78125 0.6171875
		 0.7578125 0.546875 0.7578125 0.546875 0.78125 0.5546875 0.7578125 0.5546875 0.7421875
		 0.640625 0.7421875 0.640625 0.7578125 0.4765625 0.75390625 0.4765625 0.74609375 0.5546875
		 0.74609375 0.5546875 0.75390625;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.021236451 0.71360534 0.5 -0.10839219 -0.28258944 0.5
		 -0.10839219 -0.28258944 -2 -0.021236451 0.71360534 -2 -9.98318386 1.58516276 -2 -10.070339203 0.58896798 -2
		 -10.070339203 0.58896798 0.5 -9.98318386 1.58516276 0.5;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "LOpendWing01_mesh02" -p "LOpendWing01";
	rename -uid "80AE0CFA-4569-3FCA-FC95-EB8AC81913DE";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape14" -p "LOpendWing01_mesh02";
	rename -uid "81500F91-48C9-955A-332F-7EA77EE57A4A";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.4609375 0.7578125
		 0.4609375 0.75 0.4765625 0.75 0.4765625 0.7578125 0.5546875 0.7578125 0.5546875 0.75
		 0.5703125 0.75 0.5703125 0.7578125 0.546875 0.7578125 0.546875 0.78125 0.4765625
		 0.78125 0.4765625 0.7578125 0.6171875 0.78125 0.6171875 0.7578125 0.546875 0.7578125
		 0.546875 0.78125 0.55859375 0.75 0.55859375 0.7421875 0.63671875 0.7421875 0.63671875
		 0.75 0.4765625 0.7578125 0.4765625 0.75 0.5546875 0.75 0.5546875 0.7578125;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2.16528511 0.69728678 2.35664105 2.07812953 -0.29890797 2.35664105
		 1.75305569 -0.2704677 -0.12197106 1.84021151 0.72572702 -0.12197106 -8.036509514 1.58982813 1.18329084
		 -8.12366581 0.59363341 1.18329084 -7.79859161 0.56519318 3.6619029 -7.71143579 1.5613879 3.6619029;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "LOpendWing01_mesh03" -p "LOpendWing01";
	rename -uid "66ABF89E-4D4C-6C2A-C5EA-238B29EA5C93";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape15" -p "LOpendWing01_mesh03";
	rename -uid "38F991A9-439C-A767-895C-74A7509D660F";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.46105957 0.75769043
		 0.46105957 0.75012207 0.47644043 0.75012207 0.47644043 0.75769043 0.51574707 0.75769043
		 0.51574707 0.75012207 0.53112793 0.75012207 0.53112793 0.75769043 0.51550293 0.75793457
		 0.51550293 0.77331543 0.47668457 0.77331543 0.47668457 0.75793457 0.55456543 0.77331543
		 0.55456543 0.75793457 0.51574707 0.75793457 0.51574707 0.77331543 0.53137207 0.75769043
		 0.53137207 0.75012207 0.57019043 0.75012207 0.57019043 0.75769043 0.47668457 0.75769043
		 0.47668457 0.75012207 0.51550293 0.75012207 0.51550293 0.75769043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2.33157039 0.68273872 4.19006968 2.24441457 -0.31345603 4.19006968
		 1.59982908 -0.25706211 1.77525508 1.6869849 0.73913264 1.77525508 -3.12426615 1.16006255 3.069350243
		 -3.21142173 0.16386782 3.069350243 -2.56683636 0.10747389 5.48416471 -2.47968054 1.10366869 5.48416471;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "Closed" -p "Wings";
	rename -uid "E8304596-44CB-C1FA-0CEF-EAB2CAB7BC1C";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Closed";
	setAttr -l on ".bbRest";
createNode joint -n "LClosedWing" -p "Closed";
	rename -uid "A0E0C866-44CF-18C0-3343-30A78D549962";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "LClosedWing";
	setAttr -l on ".bbRest";
createNode transform -n "LClosedWing_mesh00" -p "LClosedWing";
	rename -uid "F79B3326-4505-337E-D1A4-1399C36A1C66";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape16" -p "LClosedWing_mesh00";
	rename -uid "DD203EF5-4B8E-F62C-60C6-5BBD7151AAB4";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.328125 0.59375
		 0.328125 0.5625 0.375 0.5625 0.375 0.59375 0.296875 0.59375 0.296875 0.5625 0.25
		 0.5625 0.25 0.59375 0.3125 0.59375 0.3125 0.640625 0.296875 0.640625 0.296875 0.59375
		 0.328125 0.640625 0.328125 0.59375 0.3125 0.59375 0.3125 0.640625 0.3125 0.59375
		 0.3125 0.5625 0.328125 0.5625 0.328125 0.59375 0.3125 0.59375 0.3125 0.5625 0.296875
		 0.5625 0.296875 0.59375;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -2.87307167 1.40713632 4 -3.22169471 -2.57764244 4
		 -3.22169471 -2.57764244 -2 -2.87307167 1.40713632 -2 -4.86546087 1.58144784 -2 -5.21408415 -2.40333104 -2
		 -5.21408415 -2.40333104 4 -4.86546087 1.58144784 4;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "RClosedWing" -p "Closed";
	rename -uid "7B3FD65D-443E-9E67-9FFE-5B97DB774A25";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "RClosedWing";
	setAttr -l on ".bbRest";
createNode transform -n "RClosedWing_mesh00" -p "RClosedWing";
	rename -uid "5B7B07A9-4A50-7606-68E1-DB898C436D73";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape17" -p "RClosedWing_mesh00";
	rename -uid "A6BD4566-4B0C-308E-695C-15B720523CBC";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.25012207 0.59362793
		 0.25012207 0.56262207 0.29675293 0.56262207 0.29675293 0.59362793 0.31262207 0.59362793
		 0.31262207 0.56262207 0.35925293 0.56262207 0.35925293 0.59362793 0.31237793 0.59387207
		 0.31237793 0.64050293 0.29699707 0.64050293 0.29699707 0.59387207 0.32800293 0.64050293
		 0.32800293 0.59387207 0.31262207 0.59387207 0.31262207 0.64050293 0.35949707 0.59362793
		 0.35949707 0.56262207 0.37487793 0.56262207 0.37487793 0.59362793 0.29699707 0.59362793
		 0.29699707 0.56262207 0.31237793 0.56262207 0.31237793 0.59362793;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  4.86546087 1.58144784 4 5.21408415 -2.40333104 4
		 5.21408415 -2.40333104 -2 4.86546087 1.58144784 -2 2.87307167 1.40713632 -2 3.22169471 -2.57764244 -2
		 3.22169471 -2.57764244 4 2.87307167 1.40713632 4;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "Butt" -p "BodyAccessory";
	rename -uid "15E522D5-4BF6-7FC8-BBF4-E2836D9AB8FD";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Butt";
	setAttr -l on ".bbRest" -type "double3" 0 -14 8 ;
	setAttr -l on ".bbRest";
createNode joint -n "Tail" -p "Butt";
	rename -uid "18C027A1-4FA0-4385-AA5D-04866F862024";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Tail";
	setAttr -l on ".bbRest" -type "double3" 0 16 0 ;
	setAttr -l on ".bbRest";
createNode transform -n "Style09Tail_Preview" -p "Tail";
	rename -uid "25D29F43-4AB6-F556-F392-3E92A75DF1FB";
createNode transform -n "Style09Tail_Preview_mesh00" -p "Style09Tail_Preview";
	rename -uid "C5CAED44-47B9-FA13-A1BE-E082870605A7";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape63" -p "Style09Tail_Preview_mesh00";
	rename -uid "C7B6146E-4E05-5840-7390-FDA85BCD1438";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.015625 0.5625 0.015625
		 0.515625 0.09375 0.515625 0.09375 0.5625 0.015625 0.609375 0.015625 0.5625 0.09375
		 0.5625 0.09375 0.609375 0.15625 0.53125 0.15625 0.609375 0.109375 0.609375 0.109375
		 0.53125 0.15625 0.53125 0.15625 0.453125 0.109375 0.453125 0.109375 0.53125 0.0625
		 0.515625 0.0625 0.46875 0.109375 0.46875 0.109375 0.515625 0.015625 0.515625 0.015625
		 0.46875 0.0625 0.46875 0.0625 0.515625;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  0.51097935 4.10884762 3.61952615 -0.055048231 2.15628672 5.12552071
		 0.53451806 -1.11652911 1.10381806 1.10054564 0.83603173 -0.40217626 -1.81531787 1.15279591 -1.087409854
		 -2.38134551 -0.79976493 0.4185845 -2.97091174 2.47305083 4.44028711 -2.4048841 4.4256115 2.93429279;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh01" -p "Style09Tail_Preview";
	rename -uid "BE5E39E0-4C06-17BD-A1A0-369D3D9DEA30";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape64" -p "Style09Tail_Preview_mesh01";
	rename -uid "78471C24-4C1A-4A1B-1C17-1B86563792CD";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.1875 0.5625 0.1875
		 0.515625 0.25 0.515625 0.25 0.5625 0.1875 0.609375 0.1875 0.5625 0.25 0.5625 0.25
		 0.609375 0.234375 0.453125 0.234375 0.515625 0.1875 0.515625 0.1875 0.453125 0.28125
		 0.515625 0.28125 0.453125 0.234375 0.453125 0.234375 0.515625 0.25 0.5625 0.25 0.515625
		 0.296875 0.515625 0.296875 0.5625 0.25 0.609375 0.25 0.5625 0.296875 0.5625 0.296875
		 0.609375;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.44659501 3.90104938 7.69492245 -0.75227469 0.56374484 7.45293474
		 0.22659802 0.76922917 3.38254285 0.5322777 4.10653353 3.62453079 -2.42618132 4.42792511 2.9292872
		 -2.73186111 1.090620637 2.68729925 -3.71073365 0.88513637 6.75769138 -3.40505409 4.22244072 6.99967909;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh02" -p "Style09Tail_Preview";
	rename -uid "9E57F4E6-453C-57D7-7084-67B6808B72B9";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape65" -p "Style09Tail_Preview_mesh02";
	rename -uid "A04FA323-45F9-0B2A-0815-828084478C4A";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.3125 0.5625 0.3125
		 0.515625 0.375 0.515625 0.375 0.5625 0.3125 0.609375 0.3125 0.5625 0.375 0.5625 0.375
		 0.609375 0.359375 0.453125 0.359375 0.515625 0.3125 0.515625 0.3125 0.453125 0.40625
		 0.515625 0.40625 0.453125 0.359375 0.453125 0.359375 0.515625 0.375 0.5625 0.375
		 0.515625 0.421875 0.515625 0.421875 0.5625 0.375 0.609375 0.375 0.5625 0.421875 0.5625
		 0.421875 0.609375;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -1.42497408 1.10033262 10.66021252 -1.15739989 -1.44387281 8.34549332
		 -0.15772317 1.35453117 5.38520861 -0.42529738 3.89873672 7.69992733 -3.42635202 4.22475529 6.99467373
		 -3.15877771 1.68054998 4.67995501 -4.15845442 -1.117854 7.64024019 -4.42602873 1.42635143 9.95495892;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh03" -p "Style09Tail_Preview";
	rename -uid "5E3FAC1A-4D20-5C7E-4CF1-9399DAC67204";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape66" -p "Style09Tail_Preview_mesh03";
	rename -uid "B717FD19-4AFB-3F39-A821-74BFA4F9E325";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.4375 0.5625 0.4375
		 0.515625 0.5 0.515625 0.5 0.5625 0.4375 0.609375 0.4375 0.5625 0.5 0.5625 0.5 0.609375
		 0.484375 0.453125 0.484375 0.515625 0.4375 0.515625 0.4375 0.453125 0.53125 0.515625
		 0.53125 0.453125 0.484375 0.453125 0.484375 0.515625 0.5 0.5625 0.5 0.515625 0.546875
		 0.515625 0.546875 0.5625 0.5 0.609375 0.5 0.5625 0.546875 0.5625 0.546875 0.609375;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -1.99462712 -3.1832006 11.20079422 -1.29503775 -3.68096781 7.99373913
		 -0.70408678 0.60025108 7.45816135 -1.40367603 1.098018408 10.66521645 -4.44732618 1.42866457 9.94995308
		 -3.74773717 0.9308973 6.74289799 -4.3386879 -3.35032153 7.27847576 -5.038277626 -2.85255432 10.48553085;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh04" -p "Style09Tail_Preview";
	rename -uid "1479C2B5-4635-7BCA-77D7-7CAABCCA9FE4";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape67" -p "Style09Tail_Preview_mesh04";
	rename -uid "491789EC-4F2C-1E14-5497-828F26BA1A85";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.5625 0.5625 0.5625
		 0.515625 0.671875 0.515625 0.671875 0.5625 0.5625 0.609375 0.5625 0.5625 0.671875
		 0.5625 0.671875 0.609375 0.71875 0.5 0.71875 0.609375 0.671875 0.609375 0.671875
		 0.5 0.765625 0.609375 0.765625 0.5 0.71875 0.5 0.71875 0.609375 0.609375 0.515625
		 0.609375 0.46875 0.65625 0.46875 0.65625 0.515625 0.5625 0.515625 0.5625 0.46875
		 0.609375 0.46875 0.609375 0.515625;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -1.87300622 -9.17136097 8.011808395 -1.082384825 -7.72075367 5.31806421
		 -1.18270791 -1.73490763 8.5120554 -1.97332931 -3.18551493 11.2057991 -5.059575081 -2.85024118 10.48052502
		 -4.2689538 -1.399634 7.78678131 -4.1686306 -7.38547993 4.5927906 -4.95925188 -8.83608723 7.28653431;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh05" -p "Style09Tail_Preview";
	rename -uid "40D4906B-4AC0-77BE-4ED0-A496B3F60A64";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape68" -p "Style09Tail_Preview_mesh05";
	rename -uid "B9419DA2-490F-F91E-42FF-F2980A6FA50B";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.859375 0.59375
		 0.859375 0.53125 0.921875 0.53125 0.921875 0.59375 0.796875 0.59375 0.796875 0.53125
		 0.859375 0.53125 0.859375 0.59375 0.921875 0.46875 0.921875 0.53125 0.859375 0.53125
		 0.859375 0.46875 0.984375 0.53125 0.984375 0.46875 0.921875 0.46875 0.921875 0.53125
		 0.921875 0.59375 0.921875 0.53125 0.984375 0.53125 0.984375 0.59375 0.796875 0.53125
		 0.796875 0.46875 0.859375 0.46875 0.859375 0.53125;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.82743591 -7.74571133 4.12494659 -0.74359488 -3.77314949 5.60458279
		 -1.81046236 -5.19648457 9.48643875 -1.89430332 -9.1690464 8.0068035126 -5.87312126 -8.73680878 7.071773529
		 -5.78927994 -4.76424694 8.55140972 -4.72241259 -3.34091163 4.6695528 -4.80625343 -7.31347322 3.18991685;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh06" -p "Style09Tail_Preview";
	rename -uid "EC38902F-43BA-E713-AEBA-529917800DBE";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape69" -p "Style09Tail_Preview_mesh06";
	rename -uid "BC99441D-4C40-E6C6-28C6-42B661F37B4B";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.015625 0.1875 0.015625
		 0.140625 0.109375 0.140625 0.109375 0.1875 0.015625 0.234375 0.015625 0.1875 0.109375
		 0.1875 0.109375 0.234375 0.0625 0.046875 0.0625 0.140625 0.015625 0.140625 0.015625
		 0.046875 0.109375 0.140625 0.109375 0.046875 0.0625 0.046875 0.0625 0.140625 0.109375
		 0.1875 0.109375 0.140625 0.15625 0.140625 0.15625 0.1875 0.109375 0.234375 0.109375
		 0.1875 0.15625 0.1875 0.15625 0.234375;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2.55756974 4.80257702 3.65272355 2.63607717 2.3099122 5.52751923
		 2.17551684 -1.22892499 0.84168762 2.09700942 1.26373959 -1.033107996 -0.86494708 1.34388781 -0.8025133
		 -0.78643966 -1.14877677 1.072282434 -0.32587931 2.39006042 5.75811386 -0.40438673 4.88272524 3.88331842;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh07" -p "Style09Tail_Preview";
	rename -uid "3B6AD6DA-474B-8CE8-428E-9C9BC18F45C3";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape70" -p "Style09Tail_Preview_mesh07";
	rename -uid "5EE634CC-4FFF-DCE3-907E-43B3F42333B8";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.171875 0.171875
		 0.171875 0.109375 0.25 0.109375 0.25 0.171875 0.171875 0.234375 0.171875 0.171875
		 0.25 0.171875 0.25 0.234375 0.21875 0.03125 0.21875 0.109375 0.171875 0.109375 0.171875
		 0.03125 0.265625 0.109375 0.265625 0.03125 0.21875 0.03125 0.21875 0.109375 0.25
		 0.171875 0.25 0.109375 0.296875 0.109375 0.296875 0.171875 0.25 0.234375 0.25 0.171875
		 0.296875 0.171875 0.296875 0.234375;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2.9514246 4.92196751 8.38669777 2.85200477 0.93469125 8.49552822
		 2.48007512 0.81470776 3.75984669 2.57949495 4.80198383 3.65101647 -0.42631292 4.8833189 3.88502526
		 -0.52573276 0.89604253 3.99385524 -0.15380301 1.01602602 8.72953606 -0.054383136 5.0033020973 8.62070656;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh08" -p "Style09Tail_Preview";
	rename -uid "28456BE0-48F1-9BB2-CFFA-EB93611648B7";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape71" -p "Style09Tail_Preview_mesh08";
	rename -uid "674EF682-4370-156B-0414-8BB95B194FDF";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.296875 0.171875
		 0.296875 0.109375 0.375 0.109375 0.375 0.171875 0.296875 0.234375 0.296875 0.171875
		 0.375 0.171875 0.375 0.234375 0.34375 0.03125 0.34375 0.109375 0.296875 0.109375
		 0.296875 0.03125 0.390625 0.109375 0.390625 0.03125 0.34375 0.03125 0.34375 0.109375
		 0.375 0.171875 0.375 0.109375 0.421875 0.109375 0.421875 0.171875 0.375 0.234375
		 0.375 0.171875 0.421875 0.171875 0.421875 0.234375;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  3.16810274 1.73494041 11.99407768 2.87133718 -1.37602258 9.26344776
		 2.67658424 1.81041086 5.65436077 2.97334981 4.92137384 8.38499069 -0.076309167 5.0038952827 8.62241364
		 -0.37307486 1.89293218 5.89178371 -0.17832193 -1.29350126 9.5008707 0.11844376 1.81746173 12.23150063;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh09" -p "Style09Tail_Preview";
	rename -uid "42BE9A4F-4842-19E0-802C-6B834054B5E5";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape72" -p "Style09Tail_Preview_mesh09";
	rename -uid "7690E442-49EC-8056-20AE-A2BA743B399F";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.421875 0.171875
		 0.421875 0.109375 0.5 0.109375 0.5 0.171875 0.421875 0.234375 0.421875 0.171875 0.5
		 0.171875 0.5 0.234375 0.46875 0.03125 0.46875 0.109375 0.421875 0.109375 0.421875
		 0.03125 0.515625 0.109375 0.515625 0.03125 0.46875 0.03125 0.46875 0.109375 0.5 0.171875
		 0.5 0.109375 0.546875 0.109375 0.546875 0.171875 0.5 0.234375 0.5 0.171875 0.546875
		 0.171875 0.546875 0.234375;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  3.10713744 -3.48031926 12.7401104 2.7515974 -4.098697662 8.38817978
		 2.83448911 1.11596811 7.64044094 3.19002914 1.73434663 11.99237156 0.096518598 1.81805456 12.2332077
		 -0.25902152 1.19967604 7.88127756 -0.3419131 -4.014989853 8.62901688 0.013627009 -3.39661121 12.98094654;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh10" -p "Style09Tail_Preview";
	rename -uid "26469EB4-43AB-1254-E5E1-969D50A648A8";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape73" -p "Style09Tail_Preview_mesh10";
	rename -uid "B80686BB-4687-5E51-B7A8-FFAF37D352E3";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.546875 0.109375
		 0.546875 0.046875 0.671875 0.046875 0.671875 0.109375 0.546875 0.234375 0.546875
		 0.171875 0.671875 0.171875 0.671875 0.234375 0.71875 0.109375 0.71875 0.234375 0.671875
		 0.234375 0.671875 0.109375 0.765625 0.234375 0.765625 0.109375 0.71875 0.109375 0.71875
		 0.234375 0.671875 0.109375 0.671875 0.046875 0.71875 0.046875 0.71875 0.109375 0.546875
		 0.171875 0.546875 0.109375 0.59375 0.109375 0.59375 0.171875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2.93550301 -11.6994276 13.10868168 2.58842516 -11.88914108 8.71645641
		 2.78198481 -3.67062593 8.34617805 3.12906265 -3.48091245 12.73840332 -0.0082991663 -3.39601803 12.98265362
		 -0.35537702 -3.58573151 8.59042835 -0.54893655 -11.8042469 8.96070671 -0.2018587 -11.61453342 13.35293198;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh11" -p "Style09Tail_Preview";
	rename -uid "BA24A467-4428-FC48-61C5-319ADC488EE1";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape74" -p "Style09Tail_Preview_mesh11";
	rename -uid "8B98766C-4B84-DD79-55A0-A281FCD343AA";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.78125 0.140625
		 0.78125 0.0625 0.859375 0.0625 0.859375 0.140625 0.78125 0.21875 0.78125 0.140625
		 0.859375 0.140625 0.859375 0.21875 0.984375 0.140625 0.984375 0.21875 0.921875 0.21875
		 0.921875 0.140625 0.984375 0.140625 0.984375 0.0625 0.921875 0.0625 0.921875 0.140625
		 0.859375 0.140625 0.859375 0.0625 0.921875 0.0625 0.921875 0.140625 0.859375 0.21875
		 0.859375 0.140625 0.921875 0.140625 0.921875 0.21875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  4.33206654 -9.035859108 15.37721539 4.070261955 -13.7665596 13.65863037
		 3.72855926 -11.91999245 8.62769318 3.99036384 -7.18929291 10.34627819 -0.26520616 -7.074140549 10.67758369
		 -0.52701074 -11.80484104 8.95899868 -0.18530791 -13.65140724 13.98993587 0.076496676 -8.92070675 15.70852089;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh12" -p "Style09Tail_Preview";
	rename -uid "2BF7249D-4C97-6441-282A-44B0CA0FCB9D";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape75" -p "Style09Tail_Preview_mesh12";
	rename -uid "6EB7F37C-4B91-3950-D4D9-5581265BBF5F";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.015625 0.390625
		 0.015625 0.34375 0.109375 0.34375 0.109375 0.390625 0.015625 0.4375 0.015625 0.390625
		 0.109375 0.390625 0.109375 0.4375 0.078125 0.25 0.078125 0.34375 0.046875 0.34375
		 0.046875 0.25 0.109375 0.34375 0.109375 0.25 0.078125 0.25 0.078125 0.34375 0.015625
		 0.296875 0.015625 0.25 0.046875 0.25 0.046875 0.296875 0.015625 0.34375 0.015625
		 0.296875 0.046875 0.296875 0.046875 0.34375;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  1.14645767 5.34304237 3.73467898 0.87805414 3.24273825 5.42606354
		 0.94873983 -0.46121505 0.83783615 1.21714342 1.63908923 -0.85354841 -1.073372126 1.79925776 -1.018135548
		 -1.34177566 -0.30104658 0.67324901 -1.4124614 3.40290666 5.26147652 -1.14405787 5.50321102 3.57009196;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh13" -p "Style09Tail_Preview";
	rename -uid "15B0538E-4AC5-F9BC-5334-1D9BDF35E1A8";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape76" -p "Style09Tail_Preview_mesh13";
	rename -uid "10C3FB3A-44D3-4A54-3224-FC98FE53FBCD";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.140625 0.375 0.140625
		 0.3125 0.21875 0.3125 0.21875 0.375 0.140625 0.4375 0.140625 0.375 0.21875 0.375
		 0.21875 0.4375 0.25 0.359375 0.25 0.4375 0.21875 0.4375 0.21875 0.359375 0.25 0.359375
		 0.25 0.28125 0.21875 0.28125 0.21875 0.359375 0.171875 0.3125 0.171875 0.25 0.203125
		 0.25 0.203125 0.3125 0.140625 0.3125 0.140625 0.25 0.171875 0.25 0.171875 0.3125;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  0.78919005 5.18758583 8.86309814 0.50553191 0.97970808 8.71578407
		 0.88468975 1.13363433 3.58893847 1.16834795 5.3415122 3.73625183 -1.16594803 5.50474167 3.56851888
		 -1.44960618 1.29686415 3.42120528 -1.82876396 1.1429379 8.54805088 -1.54510581 5.35081577 8.69536495;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh14" -p "Style09Tail_Preview";
	rename -uid "2AEECBA4-4D94-5CF3-0378-A8A9AABC54E3";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape77" -p "Style09Tail_Preview_mesh14";
	rename -uid "038BBC75-49DF-C041-3D05-338DE9B5C955";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.265625 0.375 0.265625
		 0.3125 0.359375 0.3125 0.359375 0.375 0.265625 0.4375 0.265625 0.375 0.359375 0.375
		 0.359375 0.4375 0.390625 0.34375 0.390625 0.4375 0.359375 0.4375 0.359375 0.34375
		 0.390625 0.34375 0.390625 0.25 0.359375 0.25 0.359375 0.34375 0.296875 0.3125 0.296875
		 0.25 0.328125 0.25 0.328125 0.3125 0.265625 0.3125 0.265625 0.25 0.296875 0.25 0.296875
		 0.3125;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  0.21041813 1.19824064 13.3431797 0.19147579 -2.019330502 10.47560692
		 0.7921384 1.96848404 5.99709702 0.81108075 5.18605518 8.8646698 -1.56699574 5.35234642 8.69379139
		 -1.5859381 2.1347754 5.82621813 -2.18660069 -1.85303915 10.30472755 -2.16765833 1.36453199 13.17230129;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh15" -p "Style09Tail_Preview";
	rename -uid "30ED36DB-4AB2-1D89-4725-129355E21FAA";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape78" -p "Style09Tail_Preview_mesh15";
	rename -uid "EDB79656-4033-2DC6-2144-4DBCF1E3D94B";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.40625 0.34375 0.40625
		 0.265625 0.484375 0.265625 0.484375 0.34375 0.40625 0.421875 0.40625 0.34375 0.484375
		 0.34375 0.484375 0.421875 0.546875 0.34375 0.546875 0.421875 0.515625 0.421875 0.515625
		 0.34375 0.546875 0.34375 0.546875 0.265625 0.515625 0.265625 0.515625 0.34375 0.484375
		 0.34375 0.484375 0.265625 0.515625 0.265625 0.515625 0.34375 0.484375 0.421875 0.484375
		 0.34375 0.515625 0.34375 0.515625 0.421875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.15612505 -3.51767802 14.16265392 0.10766082 -4.31008673 9.72047997
		 0.49609402 0.40430123 8.90257931 0.23230813 1.19671011 13.34475231 -2.18954873 1.36606288 13.17072773
		 -1.92576289 0.573654 8.72855377 -2.31419611 -4.1407342 9.54645538 -2.57798195 -3.34832525 13.98862934;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh16" -p "Style09Tail_Preview";
	rename -uid "BBCE5BAD-4123-61DF-5492-80A97F24B1FC";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape79" -p "Style09Tail_Preview_mesh16";
	rename -uid "7A8F69CD-4B8C-413C-B90B-D0892FCD92C2";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.5625 0.375 0.5625
		 0.3125 0.71875 0.3125 0.71875 0.375 0.5625 0.4375 0.5625 0.375 0.71875 0.375 0.71875
		 0.4375 0.75 0.28125 0.75 0.4375 0.71875 0.4375 0.71875 0.28125 0.78125 0.4375 0.78125
		 0.28125 0.75 0.28125 0.75 0.4375 0.59375 0.3125 0.59375 0.25 0.625 0.25 0.625 0.3125
		 0.5625 0.3125 0.5625 0.25 0.59375 0.25 0.59375 0.3125;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.54589832 -12.98929405 10.67739105 -0.17893137 -11.61669731 6.90615559
		 0.23273167 -2.14661193 10.39299202 -0.13423528 -3.51920891 14.16422653 -2.59987259 -3.34679484 13.98705578
		 -2.23290563 -1.97419775 10.21582127 -2.64456868 -11.44428349 6.72898531 -3.011535645 -12.81688023 10.5002203;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09Tail_Preview_mesh17" -p "Style09Tail_Preview";
	rename -uid "1B639D5E-4456-656F-4379-C584345EB025";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape80" -p "Style09Tail_Preview_mesh17";
	rename -uid "E81A7AD7-4442-DCD4-E4AE-8D9AD7093103";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.8125 0.34375 0.8125
		 0.265625 0.890625 0.265625 0.890625 0.34375 0.8125 0.421875 0.8125 0.34375 0.890625
		 0.34375 0.890625 0.421875 0.984375 0.34375 0.984375 0.421875 0.9375 0.421875 0.9375
		 0.34375 0.984375 0.34375 0.984375 0.265625 0.9375 0.265625 0.9375 0.34375 0.890625
		 0.34375 0.890625 0.265625 0.9375 0.265625 0.9375 0.34375 0.890625 0.421875 0.890625
		 0.34375 0.9375 0.34375 0.9375 0.421875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.56039858 -10.86956787 13.85113335 -0.58175319 -14.73441505 10.38723278
		 -0.11425531 -11.62121964 6.91080379 -0.092900679 -7.75637341 10.37470436 -3.51573873 -7.51702499 10.12875271
		 -3.5370934 -11.38187122 6.66485262 -4.004591465 -14.49506664 10.14128208 -3.98323679 -10.63022041 13.60518265;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "BodyParts" -p "Body";
	rename -uid "EBBAEE4F-4DDB-7198-666F-69A2834EBF64";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "BodyParts";
	setAttr -l on ".bbRest";
createNode joint -n "Legs" -p "BodyParts";
	rename -uid "1E8D31A9-4419-75BC-2BE1-57AB13AAA974";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Legs";
	setAttr -l on ".bbRest" -type "double3" 0 -14 0 ;
	setAttr -l on ".bbRest";
createNode joint -n "ForeLegs" -p "Legs";
	rename -uid "84C6979F-4758-FAF6-978F-7FA7788E6835";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "ForeLegs";
	setAttr -l on ".bbRest";
createNode joint -n "LForeLeg" -p "ForeLegs";
	rename -uid "6DB5C420-4037-5512-D5F4-AD820F573C60";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "LForeLeg";
	setAttr -l on ".bbRest" -type "double3" -3 13 -4 ;
	setAttr -l on ".bbRest";
createNode transform -n "LForeLeg_mesh00" -p "LForeLeg";
	rename -uid "18B80BC2-4206-1FF3-0A69-CBB84479CFF8";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape18" -p "LForeLeg_mesh00";
	rename -uid "DE20C815-4109-BAFB-DA42-DCA53295D4FF";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.34387207 0.56237793
		 0.34387207 0.51574707 0.37487793 0.51574707 0.37487793 0.56237793 0.40637207 0.56237793
		 0.40637207 0.51574707 0.43737793 0.51574707 0.43737793 0.56237793 0.40612793 0.56262207
		 0.40612793 0.59362793 0.37512207 0.59362793 0.37512207 0.56262207 0.43737793 0.59362793
		 0.43737793 0.56262207 0.40637207 0.56262207 0.40637207 0.59362793 0.43762207 0.56237793
		 0.43762207 0.51574707 0.46862793 0.51574707 0.46862793 0.56237793 0.37512207 0.56237793
		 0.37512207 0.51574707 0.40612793 0.51574707 0.40612793 0.56237793;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2.5 0 2.5 2.5 -6 2.5 2.5 -6 -1.5 2.5 0 -1.5
		 -1.5 0 -1.5 -1.5 -6 -1.5 -1.5 -6 2.5 -1.5 0 2.5;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "LFrontCalf" -p "LForeLeg";
	rename -uid "A22BC533-4695-5271-BBF3-ABB11D71CB99";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "LFrontCalf";
	setAttr -l on ".bbRest" -type "double3" 0.5 -5 0 ;
	setAttr -l on ".bbRest";
createNode transform -n "LFrontCalf_mesh00" -p "LFrontCalf";
	rename -uid "2AC1B71D-4544-59E0-23C1-F99237E7DAEB";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape19" -p "LFrontCalf_mesh00";
	rename -uid "9F9C2F8E-43E6-F936-477A-9F8A103071E0";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.37512207 0.91394043
		 0.37512207 0.86730957 0.40612793 0.86730957 0.40612793 0.91394043 0.43762207 0.91394043
		 0.43762207 0.86730957 0.46862793 0.86730957 0.46862793 0.91394043 0.43737793 0.91418457
		 0.43737793 0.94519043 0.40637207 0.94519043 0.40637207 0.91418457 0.46862793 0.94519043
		 0.46862793 0.91418457 0.43762207 0.91418457 0.43762207 0.94519043 0.46887207 0.91394043
		 0.46887207 0.86730957 0.49987793 0.86730957 0.49987793 0.91394043 0.40637207 0.91394043
		 0.40637207 0.86730957 0.43737793 0.86730957 0.43737793 0.91394043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2 0 2.5 2 -6 2.5 2 -6 -1.5 2 0 -1.5 -2 0 -1.5
		 -2 -6 -1.5 -2 -6 2.5 -2 0 2.5;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "LFrontHoof" -p "LFrontCalf";
	rename -uid "CBD65AE7-4DA5-57F0-456C-10B0C88D9B06";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "LFrontHoof";
	setAttr -l on ".bbRest" -type "double3" 0 -5 -1.5 ;
	setAttr -l on ".bbRest";
createNode transform -n "LFrontHoof_mesh00" -p "LFrontHoof";
	rename -uid "0B4BFB63-4BB8-1DD6-4EFB-7EBCA9A84E44";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape20" -p "LFrontHoof_mesh00";
	rename -uid "C01E97AF-4C9B-8154-A249-15BBD3460778";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.43762207 0.67956543
		 0.43762207 0.65637207 0.46862793 0.65637207 0.46862793 0.67956543 0.50012207 0.67956543
		 0.50012207 0.65637207 0.53112793 0.65637207 0.53112793 0.67956543 0.49987793 0.67980957
		 0.49987793 0.71081543 0.46887207 0.71081543 0.46887207 0.67980957 0.53112793 0.71081543
		 0.53112793 0.67980957 0.50012207 0.67980957 0.50012207 0.71081543 0.53137207 0.67956543
		 0.53137207 0.65637207 0.56237793 0.65637207 0.56237793 0.67956543 0.46887207 0.67956543
		 0.46887207 0.65637207 0.49987793 0.65637207 0.49987793 0.67956543;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2 0 4 2 -3 4 2 -3 0 2 0 0 -2 0 0 -2 -3 0
		 -2 -3 4 -2 0 4;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "LFrontHoofLocator" -p "LFrontHoof";
	rename -uid "C81E4E72-4B0A-68E6-A540-E18ECFFD4040";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "LFrontHoofLocator";
	setAttr -l on ".bbRest" -type "double3" 0 0 3 ;
	setAttr -l on ".bbRest";
createNode joint -n "RForeLeg" -p "ForeLegs";
	rename -uid "E98D2F98-4F96-6526-7BBB-D197FE1AB769";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "RForeLeg";
	setAttr -l on ".bbRest" -type "double3" 3 13 -4 ;
	setAttr -l on ".bbRest";
createNode transform -n "RForeLeg_mesh00" -p "RForeLeg";
	rename -uid "D2EC8C7C-4E22-BEA5-39B8-699FA13FCFC1";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape21" -p "RForeLeg_mesh00";
	rename -uid "DE92D154-469F-2FC7-E195-28ABC6EC4665";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.00012207031 0.56237793
		 0.00012207031 0.51574707 0.03112793 0.51574707 0.03112793 0.56237793 0.06262207 0.56237793
		 0.06262207 0.51574707 0.09362793 0.51574707 0.09362793 0.56237793 0.06237793 0.56262207
		 0.06237793 0.59362793 0.03137207 0.59362793 0.03137207 0.56262207 0.09362793 0.59362793
		 0.09362793 0.56262207 0.06262207 0.56262207 0.06262207 0.59362793 0.09387207 0.56237793
		 0.09387207 0.51574707 0.12487793 0.51574707 0.12487793 0.56237793 0.03137207 0.56237793
		 0.03137207 0.51574707 0.06237793 0.51574707 0.06237793 0.56237793;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  1.5 0 2.5 1.5 -6 2.5 1.5 -6 -1.5 1.5 0 -1.5
		 -2.5 0 -1.5 -2.5 -6 -1.5 -2.5 -6 2.5 -2.5 0 2.5;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "RFrontCalf" -p "RForeLeg";
	rename -uid "24F452E2-49AD-FBFF-A5A3-FFB234C6AD47";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "RFrontCalf";
	setAttr -l on ".bbRest" -type "double3" -0.5 -5 0 ;
	setAttr -l on ".bbRest";
createNode transform -n "RFrontCalf_mesh00" -p "RFrontCalf";
	rename -uid "AF6EB0ED-490C-45AC-F964-DAADD1D0293C";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape22" -p "RFrontCalf_mesh00";
	rename -uid "77E2B47D-4831-20A7-F1E7-D28185E4ABA1";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.34387207 0.64831543
		 0.34387207 0.60168457 0.37487793 0.60168457 0.37487793 0.64831543 0.40637207 0.64831543
		 0.40637207 0.60168457 0.43737793 0.60168457 0.43737793 0.64831543 0.40612793 0.64855957
		 0.40612793 0.67956543 0.37512207 0.67956543 0.37512207 0.64855957 0.43737793 0.67956543
		 0.43737793 0.64855957 0.40637207 0.64855957 0.40637207 0.67956543 0.43762207 0.64831543
		 0.43762207 0.60168457 0.46862793 0.60168457 0.46862793 0.64831543 0.37512207 0.64831543
		 0.37512207 0.60168457 0.40612793 0.60168457 0.40612793 0.64831543;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2 0 2.5 2 -6 2.5 2 -6 -1.5 2 0 -1.5 -2 0 -1.5
		 -2 -6 -1.5 -2 -6 2.5 -2 0 2.5;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "RFrontHoof" -p "RFrontCalf";
	rename -uid "F5F2E7DA-47E1-F2DE-90CF-8D93E8BDFAB6";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "RFrontHoof";
	setAttr -l on ".bbRest" -type "double3" 0 -5 -1.5 ;
	setAttr -l on ".bbRest";
createNode transform -n "RFrontHoof_mesh00" -p "RFrontHoof";
	rename -uid "EC64D0A9-4907-B85C-96FE-679E65A249E3";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape23" -p "RFrontHoof_mesh00";
	rename -uid "65B04BFB-4A2B-A932-9F41-97B8C942F156";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.12512207 0.54675293
		 0.12512207 0.52355957 0.15612793 0.52355957 0.15612793 0.54675293 0.18762207 0.54675293
		 0.18762207 0.52355957 0.21862793 0.52355957 0.21862793 0.54675293 0.18737793 0.54699707
		 0.18737793 0.57800293 0.15637207 0.57800293 0.15637207 0.54699707 0.21862793 0.57800293
		 0.21862793 0.54699707 0.18762207 0.54699707 0.18762207 0.57800293 0.21887207 0.54675293
		 0.21887207 0.52355957 0.24987793 0.52355957 0.24987793 0.54675293 0.15637207 0.54675293
		 0.15637207 0.52355957 0.18737793 0.52355957 0.18737793 0.54675293;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2 0 4 2 -3 4 2 -3 0 2 0 0 -2 0 0 -2 -3 0
		 -2 -3 4 -2 0 4;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "RFrontHoofLocator" -p "RFrontHoof";
	rename -uid "E1575C9C-40E6-8FBB-D65F-21BA99FC4B14";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "RFrontHoofLocator";
	setAttr -l on ".bbRest" -type "double3" -0.020950000000000024 0.035250000000000004
		2.82221 ;
	setAttr -l on ".bbRest";
createNode joint -n "HindLegs" -p "Legs";
	rename -uid "DBF22BC6-466D-4804-6BAC-5BB710CE7F87";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "HindLegs";
	setAttr -l on ".bbRest";
createNode joint -n "RHindLeg" -p "HindLegs";
	rename -uid "A4239B12-4121-A02A-74EF-2EB349201086";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "RHindLeg";
	setAttr -l on ".bbRest" -type "double3" 3 13 5.5 ;
	setAttr -l on ".bbRest";
createNode transform -n "RHindLeg_mesh00" -p "RHindLeg";
	rename -uid "0DFB11F4-4F76-DAFD-9D10-7A99F0F6733E";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape24" -p "RHindLeg_mesh00";
	rename -uid "C22FA882-4493-9D22-266B-0D9B66D3460C";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.21887207 0.69519043
		 0.21887207 0.64855957 0.26550293 0.64855957 0.26550293 0.69519043 0.29699707 0.69519043
		 0.29699707 0.64855957 0.34362793 0.64855957 0.34362793 0.69519043 0.29675293 0.69543457
		 0.29675293 0.74206543 0.26574707 0.74206543 0.26574707 0.69543457 0.32800293 0.74206543
		 0.32800293 0.69543457 0.29699707 0.69543457 0.29699707 0.74206543 0.34387207 0.69519043
		 0.34387207 0.64855957 0.37487793 0.64855957 0.37487793 0.69519043 0.26574707 0.69519043
		 0.26574707 0.64855957 0.29675293 0.64855957 0.29675293 0.69519043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2.19999981 3 3.30000019 2.19999981 -3 3.30000019
		 2.19999981 -3 -2.70000005 2.19999981 3 -2.70000005 -2.099999905 3 -2.70000005 -2.099999905 -3 -2.70000005
		 -2.099999905 -3 3.30000019 -2.099999905 3 3.30000019;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "RHindCalf" -p "RHindLeg";
	rename -uid "797BD03B-4C1A-9B41-1A07-EB98A7414BFC";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "RHindCalf";
	setAttr -l on ".bbRest" -type "double3" 0 -3 1.5 ;
	setAttr -l on ".bbRest";
createNode transform -n "RHindCalf_mesh00" -p "RHindCalf";
	rename -uid "B4A885BF-4732-BE10-37A6-5EBA59AFB9AD";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape25" -p "RHindCalf_mesh00";
	rename -uid "553C9467-47ED-4CE4-A7E5-7B87BCA74D58";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.00012207031 0.66394043
		 0.00012207031 0.59387207 0.03112793 0.59387207 0.03112793 0.66394043 0.06262207 0.66394043
		 0.06262207 0.59387207 0.09362793 0.59387207 0.09362793 0.66394043 0.06237793 0.66418457
		 0.06237793 0.69519043 0.03137207 0.69519043 0.03137207 0.66418457 0.09362793 0.69519043
		 0.09362793 0.66418457 0.06262207 0.66418457 0.06262207 0.69519043 0.09387207 0.66394043
		 0.09387207 0.59387207 0.12487793 0.59387207 0.12487793 0.66394043 0.03137207 0.66394043
		 0.03137207 0.59387207 0.06237793 0.59387207 0.06237793 0.66394043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  1.9000001 0 2.5 1.9000001 -9 2.5 1.9000001 -9 -1.5
		 1.9000001 0 -1.5 -2.099999905 0 -1.5 -2.099999905 -9 -1.5 -2.099999905 -9 2.5 -2.099999905 0 2.5;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "RHindHoof" -p "RHindCalf";
	rename -uid "A4CF297B-43BA-0F4B-0BDD-79BA850796A3";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "RHindHoof";
	setAttr -l on ".bbRest" -type "double3" 0 -8 1 ;
	setAttr -l on ".bbRest";
createNode transform -n "RHindHoof_mesh00" -p "RHindHoof";
	rename -uid "7C88C5F8-4A8D-622E-571E-2FB977E90791";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape26" -p "RHindHoof_mesh00";
	rename -uid "51F4CDE0-470D-CC2E-1E9E-D68052650669";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.37512207 0.82800293
		 0.37512207 0.80480957 0.40612793 0.80480957 0.40612793 0.82800293 0.43762207 0.82800293
		 0.43762207 0.80480957 0.46862793 0.80480957 0.46862793 0.82800293 0.43737793 0.82824707
		 0.43737793 0.85925293 0.40637207 0.85925293 0.40637207 0.82824707 0.46862793 0.85925293
		 0.46862793 0.82824707 0.43762207 0.82824707 0.43762207 0.85925293 0.46887207 0.82800293
		 0.46887207 0.80480957 0.49987793 0.80480957 0.49987793 0.82800293 0.40637207 0.82800293
		 0.40637207 0.80480957 0.43737793 0.80480957 0.43737793 0.82800293;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  1.9000001 1 1.5 1.9000001 -2 1.5 1.9000001 -2 -2.5
		 1.9000001 1 -2.5 -2.099999905 1 -2.5 -2.099999905 -2 -2.5 -2.099999905 -2 1.5 -2.099999905 1 1.5;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "LHindLeg" -p "HindLegs";
	rename -uid "641697DB-4649-D0E2-AAC4-C6BAF9899E56";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "LHindLeg";
	setAttr -l on ".bbRest" -type "double3" -3 13 6 ;
	setAttr -l on ".bbRest";
createNode transform -n "LHindLeg_mesh00" -p "LHindLeg";
	rename -uid "41FED1FB-46AE-98AD-DBF4-A69674D5CE13";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape27" -p "LHindLeg_mesh00";
	rename -uid "B2A5F2DE-47B2-E2E2-4437-D093E8B5AB59";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.26574707 0.78894043
		 0.26574707 0.74230957 0.31237793 0.74230957 0.31237793 0.78894043 0.34387207 0.78894043
		 0.34387207 0.74230957 0.39050293 0.74230957 0.39050293 0.78894043 0.34362793 0.78918457
		 0.34362793 0.83581543 0.31262207 0.83581543 0.31262207 0.78918457 0.37487793 0.83581543
		 0.37487793 0.78918457 0.34387207 0.78918457 0.34387207 0.83581543 0.39074707 0.78894043
		 0.39074707 0.74230957 0.42175293 0.74230957 0.42175293 0.78894043 0.31262207 0.78894043
		 0.31262207 0.74230957 0.34362793 0.74230957 0.34362793 0.78894043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2.099999905 3 2.80000019 2.099999905 -3 2.80000019
		 2.099999905 -3 -3.20000005 2.099999905 3 -3.20000005 -2.19999981 3 -3.20000005 -2.19999981 -3 -3.20000005
		 -2.19999981 -3 2.80000019 -2.19999981 3 2.80000019;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "LHindCalf" -p "LHindLeg";
	rename -uid "997D50F4-4A4A-3C9F-4E0B-0EA4996B8BC2";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "LHindCalf";
	setAttr -l on ".bbRest" -type "double3" 0 -3 1 ;
	setAttr -l on ".bbRest";
createNode transform -n "LHindCalf_mesh00" -p "LHindCalf";
	rename -uid "A8B148C4-40EC-A6A9-E491-B398E51FEF0A";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape28" -p "LHindCalf_mesh00";
	rename -uid "72C6F5C7-4764-1E51-FB34-0FA39A7FC54D";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.12512207 0.64831543
		 0.12512207 0.57824707 0.15612793 0.57824707 0.15612793 0.64831543 0.18762207 0.64831543
		 0.18762207 0.57824707 0.21862793 0.57824707 0.21862793 0.64831543 0.18737793 0.64855957
		 0.18737793 0.67956543 0.15637207 0.67956543 0.15637207 0.64855957 0.21862793 0.67956543
		 0.21862793 0.64855957 0.18762207 0.64855957 0.18762207 0.67956543 0.21887207 0.64831543
		 0.21887207 0.57824707 0.24987793 0.57824707 0.24987793 0.64831543 0.15637207 0.64831543
		 0.15637207 0.57824707 0.18737793 0.57824707 0.18737793 0.64831543;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2.099999905 0 2.5 2.099999905 -9 2.5 2.099999905 -9 -1.5
		 2.099999905 0 -1.5 -1.9000001 0 -1.5 -1.9000001 -9 -1.5 -1.9000001 -9 2.5 -1.9000001 0 2.5;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "LHindHoof" -p "LHindCalf";
	rename -uid "C3FD176E-48CB-7FC1-ADEE-E6BF9C9CCFA7";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "LHindHoof";
	setAttr -l on ".bbRest" -type "double3" 0 -8 1 ;
	setAttr -l on ".bbRest";
createNode transform -n "LHindHoof_mesh00" -p "LHindHoof";
	rename -uid "98F4536E-40E9-5C82-1C66-4BBB18A22497";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape29" -p "LHindHoof_mesh00";
	rename -uid "E8590FC7-4425-94F4-2CA1-39A8A1C35CA0";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.40637207 0.96862793
		 0.40637207 0.94543457 0.43737793 0.94543457 0.43737793 0.96862793 0.46887207 0.96862793
		 0.46887207 0.94543457 0.49987793 0.94543457 0.49987793 0.96862793 0.46862793 0.96887207
		 0.46862793 0.99987793 0.43762207 0.99987793 0.43762207 0.96887207 0.49987793 0.99987793
		 0.49987793 0.96887207 0.46887207 0.96887207 0.46887207 0.99987793 0.50012207 0.96862793
		 0.50012207 0.94543457 0.53112793 0.94543457 0.53112793 0.96862793 0.43762207 0.96862793
		 0.43762207 0.94543457 0.46862793 0.94543457 0.46862793 0.96862793;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2.099999905 1 1.5 2.099999905 -2 1.5 2.099999905 -2 -2.5
		 2.099999905 1 -2.5 -1.9000001 1 -2.5 -1.9000001 -2 -2.5 -1.9000001 -2 1.5 -1.9000001 1 1.5;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "Neck" -p "BodyParts";
	rename -uid "65E39120-4595-FB20-0545-69A256C751EA";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Neck";
	setAttr -l on ".bbRest" -type "double3" 0 3 -2 ;
	setAttr -l on ".bbRest";
createNode transform -n "Neck_mesh00" -p "Neck";
	rename -uid "45CE175B-4FFC-9779-A801-92BAE455423F";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape30" -p "Neck_mesh00";
	rename -uid "2D9A0CAD-4CA6-C7DF-413B-C192DD56E1FD";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.23449707 0.96081543
		 0.23449707 0.91418457 0.27331543 0.91418457 0.27331543 0.96081543 0.32043457 0.96081543
		 0.32043457 0.91418457 0.35925293 0.91418457 0.35925293 0.96081543 0.32019043 0.96105957
		 0.32019043 0.99987793 0.27355957 0.99987793 0.27355957 0.96105957 0.36706543 0.99987793
		 0.36706543 0.96105957 0.32043457 0.96105957 0.32043457 0.99987793 0.35949707 0.96081543
		 0.35949707 0.91418457 0.40612793 0.91418457 0.40612793 0.96081543 0.27355957 0.96081543
		 0.27355957 0.91418457 0.32019043 0.91418457 0.32019043 0.96081543;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  3 6 1.20000005 3 0 1.20000005 3 0 -3.80000019
		 3 6 -3.80000019 -3 6 -3.80000019 -3 0 -3.80000019 -3 0 1.20000005 -3 6 1.20000005;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "Head" -p "Neck";
	rename -uid "01632E11-40DE-E820-81F9-799A7A48DEB6";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Head";
	setAttr -l on ".bbRest" -type "double3" 0 4 -1 ;
	setAttr -l on ".bbRest";
createNode transform -n "Head_mesh00" -p "Head";
	rename -uid "6D9CC36B-40A6-5447-0F0F-02ACE69C594F";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape31" -p "Head_mesh00";
	rename -uid "E5A3F50C-406B-B670-C8A3-ECB5CCBD848D";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.00012207031 0.76550293
		 0.00012207031 0.69543457 0.07019043 0.69543457 0.07019043 0.76550293 0.13293457 0.76550293
		 0.13293457 0.69543457 0.20300293 0.69543457 0.20300293 0.76550293 0.13269043 0.76574707
		 0.13269043 0.83581543 0.07043457 0.83581543 0.07043457 0.76574707 0.19519043 0.83581543
		 0.19519043 0.76574707 0.13293457 0.76574707 0.13293457 0.83581543 0.20324707 0.76550293
		 0.20324707 0.69543457 0.26550293 0.69543457 0.26550293 0.76550293 0.07043457 0.76550293
		 0.07043457 0.69543457 0.13269043 0.69543457 0.13269043 0.76550293;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  4 9 2.5 4 0 2.5 4 0 -6.5 4 9 -6.5 -4 9 -6.5
		 -4 0 -6.5 -4 0 2.5 -4 9 2.5;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "Accessories" -p "Head";
	rename -uid "D8D97668-4F6F-0D37-9954-F4B0EF5A6AED";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Accessories";
	setAttr -l on ".bbRest" -type "double3" 0 7 -7.1999999999999993 ;
	setAttr -l on ".bbRest";
createNode joint -n "Top" -p "Accessories";
	rename -uid "33F78F0B-452C-B0BF-4105-208D5C582C63";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Top";
	setAttr -l on ".bbRest";
createNode joint -n "Horn" -p "Top";
	rename -uid "A24F77F1-4460-0650-A8C1-33A4527B666B";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Horn";
	setAttr -l on ".bbRest";
createNode transform -n "Horn_mesh00" -p "Horn";
	rename -uid "770DA266-4722-6454-27BB-2FA0D5B26150";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape32" -p "Horn_mesh00";
	rename -uid "F8CDCE64-4368-2F8A-02BE-AEB39A6032D5";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.09387207 0.76550293
		 0.09387207 0.73449707 0.10144043 0.73449707 0.10144043 0.76550293 0.10949707 0.76550293
		 0.10949707 0.73449707 0.11706543 0.73449707 0.11706543 0.76550293 0.10925293 0.76574707
		 0.10925293 0.77331543 0.10168457 0.77331543 0.10168457 0.76574707 0.11706543 0.77331543
		 0.11706543 0.76574707 0.10949707 0.76574707 0.10949707 0.77331543 0.11730957 0.76550293
		 0.11730957 0.73449707 0.12487793 0.73449707 0.12487793 0.76550293 0.10168457 0.76550293
		 0.10168457 0.73449707 0.10925293 0.73449707 0.10925293 0.76550293;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  0.60000002 4.80832624 -1.27279234 0.60000002 1.76776695 1.76776695
		 0.60000002 0.91923881 0.91923881 0.60000002 3.9597981 -2.12132049 -0.69999999 3.9597981 -2.12132049
		 -0.69999999 0.91923881 0.91923881 -0.69999999 1.76776695 1.76776695 -0.69999999 4.80832624 -1.27279234;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "Ears" -p "Top";
	rename -uid "4C11DB01-4ACC-E81E-7859-FEB7588357FA";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Ears";
	setAttr -l on ".bbRest" -type "double3" 0 -7 7.1999999999999993 ;
	setAttr -l on ".bbRest";
createNode joint -n "LeftEar" -p "Ears";
	rename -uid "9FF511AF-4141-04C8-BD4D-AE8D20EF89C6";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "LeftEar";
	setAttr -l on ".bbRest" -type "double3" -4 8 1 ;
	setAttr -l on ".bbRest";
createNode transform -n "LeftEar_mesh00" -p "LeftEar";
	rename -uid "E048A80E-4509-25DE-3D46-95849DEC5063";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape33" -p "LeftEar_mesh00";
	rename -uid "550D532B-47A3-DE1D-9ED1-45BD5898BB87";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.00012207031 0.81237793
		 0.00012207031 0.77355957 0.02331543 0.77355957 0.02331543 0.81237793 0.03137207 0.81237793
		 0.03137207 0.77355957 0.05456543 0.77355957 0.05456543 0.81237793 0.03112793 0.81262207
		 0.03112793 0.83581543 0.02355957 0.83581543 0.02355957 0.81262207 0.03894043 0.83581543
		 0.03894043 0.81262207 0.03137207 0.81262207 0.03137207 0.83581543 0.05480957 0.81237793
		 0.05480957 0.77355957 0.06237793 0.77355957 0.06237793 0.81237793 0.02355957 0.81237793
		 0.02355957 0.77355957 0.03112793 0.77355957 0.03112793 0.81237793;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.55912799 3.966362 1.45315385 -0.12334929 -1.014611483 1.45315385
		 1.13968086 -0.90411067 -1.26576948 0.70390218 4.076862812 -1.26576948 -0.1989568 3.99787283 -1.68838775
		 0.2368219 -0.98310059 -1.68838775 -1.026208282 -1.093601465 1.030535579 -1.46198702 3.88737202 1.030535579;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "RightEar" -p "Ears";
	rename -uid "7603EDE4-49EE-CD74-C8E6-61BE2FA9B21E";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "RightEar";
	setAttr -l on ".bbRest" -type "double3" 4 8 1 ;
	setAttr -l on ".bbRest";
createNode transform -n "RightEar_mesh00" -p "RightEar";
	rename -uid "D9962B68-45B5-4C5E-B7E0-F38C62632CE7";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape34" -p "RightEar_mesh00";
	rename -uid "409E4E58-41F1-8198-9316-37BFCCCE3AEE";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.00012207031 0.93737793
		 0.00012207031 0.89855957 0.02331543 0.89855957 0.02331543 0.93737793 0.03137207 0.93737793
		 0.03137207 0.89855957 0.05456543 0.89855957 0.05456543 0.93737793 0.03112793 0.93762207
		 0.03112793 0.96081543 0.02355957 0.96081543 0.02355957 0.93762207 0.03894043 0.96081543
		 0.03894043 0.93762207 0.03137207 0.93762207 0.03137207 0.96081543 0.05480957 0.93737793
		 0.05480957 0.89855957 0.06237793 0.89855957 0.06237793 0.93737793 0.02355957 0.93737793
		 0.02355957 0.89855957 0.03112793 0.89855957 0.03112793 0.93737793;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  1.31820357 3.98744011 1.11761689 0.88242483 -0.99353331 1.11761689
		 -0.3806054 -0.8830325 -1.60130644 0.055173323 4.097940922 -1.60130644 -0.84768569 4.1769309 -1.17868817
		 -1.28346443 -0.80404258 -1.17868817 -0.02043419 -0.91454339 1.54023516 0.41534454 4.066430092 1.54023516;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "Mane" -p "Top";
	rename -uid "E6E94A6D-4477-5603-954C-1AAEB0CD2260";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Mane";
	setAttr -l on ".bbRest" -type "double3" 0 -7 7.1999999999999993 ;
	setAttr -l on ".bbRest";
createNode joint -n "FrontMane" -p "Mane";
	rename -uid "5B78ECE5-41D9-6E7F-8869-29936F44FDFC";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "FrontMane";
	setAttr -l on ".bbRest";
createNode transform -n "Style09FrontMane_Preview" -p "FrontMane";
	rename -uid "AABE0D23-4FDB-ADD6-BCDC-F2A1DC7EA414";
createNode transform -n "Style09FrontMane_Preview_mesh00" -p "Style09FrontMane_Preview";
	rename -uid "1FA1AB16-4827-D0EC-F3B1-F7A7377BC729";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape81" -p "Style09FrontMane_Preview_mesh00";
	rename -uid "F6968387-4367-75B2-BC37-BCBA83FE80CC";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.015625 0.953125
		 0.015625 0.921875 0.09375 0.921875 0.09375 0.953125 0.015625 0.984375 0.015625 0.953125
		 0.09375 0.953125 0.09375 0.984375 0.078125 0.8125 0.078125 0.890625 0.015625 0.890625
		 0.015625 0.8125 0.140625 0.890625 0.140625 0.8125 0.078125 0.8125 0.078125 0.890625
		 0.078125 0.921875 0.078125 0.890625 0.140625 0.890625 0.140625 0.921875 0.015625
		 0.921875 0.015625 0.890625 0.078125 0.890625 0.078125 0.921875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  1.9833107 9.20031643 2.28848767 1.93495786 6.85030699 1.63371992
		 1.2012049 8.10387993 -2.81125832 1.24955773 10.45388889 -2.15649056 -2.9657135 10.35455036 -1.4886719
		 -3.014066219 8.0045413971 -2.14343953 -2.28031325 6.75096893 2.30153871 -2.23196054 9.1009779 2.95630646;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09FrontMane_Preview_mesh01" -p "Style09FrontMane_Preview";
	rename -uid "86C91562-48B0-18EF-CEF6-52879C3A2D9D";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape82" -p "Style09FrontMane_Preview_mesh01";
	rename -uid "869543FE-4EC1-AA9A-99A0-E991DEE5BB1C";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.546875 0.953125
		 0.546875 0.921875 0.625 0.921875 0.625 0.953125 0.546875 0.984375 0.546875 0.953125
		 0.625 0.953125 0.625 0.984375 0.59375 0.8125 0.59375 0.890625 0.546875 0.890625 0.546875
		 0.8125 0.640625 0.890625 0.640625 0.8125 0.59375 0.8125 0.59375 0.890625 0.59375
		 0.921875 0.59375 0.890625 0.640625 0.890625 0.640625 0.921875 0.546875 0.921875 0.546875
		 0.890625 0.59375 0.890625 0.59375 0.921875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2.212538 9.16303444 2.49263191 2.2050302 6.8084712 1.85265231
		 2.89717555 7.90572596 -2.19240308 2.90468335 10.26028919 -1.55242348 -0.1992612 10.40395355 -2.044566393
		 -0.20676906 8.049389839 -2.68454576 -0.89891434 6.95213461 1.36050951 -0.89140648 9.3066988 2.00048899651;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09FrontMane_Preview_mesh02" -p "Style09FrontMane_Preview";
	rename -uid "BEB0D7DA-4238-08CD-22F9-4097CABDEC78";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape83" -p "Style09FrontMane_Preview_mesh02";
	rename -uid "2EA07C56-482D-5117-5B1E-46A52C25FE21";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.15625 0.953125
		 0.15625 0.921875 0.234375 0.921875 0.234375 0.953125 0.15625 0.984375 0.15625 0.953125
		 0.234375 0.953125 0.234375 0.984375 0.21875 0.8125 0.21875 0.890625 0.15625 0.890625
		 0.15625 0.8125 0.28125 0.890625 0.28125 0.8125 0.21875 0.8125 0.21875 0.890625 0.21875
		 0.921875 0.21875 0.890625 0.28125 0.890625 0.28125 0.921875 0.15625 0.921875 0.15625
		 0.890625 0.21875 0.890625 0.21875 0.921875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  1.35935593 10.25026989 -1.65993714 1.22779453 8.10225964 -2.80987048
		 0.46130171 10.54477024 -7.28464746 0.5928632 12.69277954 -6.13471413 -3.67177844 12.59227848 -5.45907354
		 -3.80333996 10.44426823 -6.60900688 -3.036847115 8.0017576218 -2.13423014 -2.9052856 10.14976788 -0.98429668;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09FrontMane_Preview_mesh03" -p "Style09FrontMane_Preview";
	rename -uid "51D954CD-4EEA-68A0-3928-11A64595BD13";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape84" -p "Style09FrontMane_Preview_mesh03";
	rename -uid "B115618B-46C0-1711-07AF-2EB07DEBFF14";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.296875 0.90625
		 0.296875 0.84375 0.359375 0.84375 0.359375 0.90625 0.296875 0.96875 0.296875 0.90625
		 0.359375 0.90625 0.359375 0.96875 0.515625 0.90625 0.515625 0.96875 0.4375 0.96875
		 0.4375 0.90625 0.515625 0.90625 0.515625 0.84375 0.4375 0.84375 0.4375 0.90625 0.359375
		 0.90625 0.359375 0.84375 0.4375 0.84375 0.4375 0.90625 0.359375 0.96875 0.359375
		 0.90625 0.4375 0.90625 0.4375 0.96875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  0.61754864 12.69336224 -6.13862514 0.99471062 8.89123917 -4.32354689
		 0.43302006 7.0093684196 -8.14886665 0.055858098 10.81149197 -9.96394444 -4.70249081 10.69935513 -9.21008682
		 -4.32532883 6.89723206 -7.39500856 -3.76363802 8.77910233 -3.56968927 -4.1408 12.5812254 -5.38476753;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09FrontMane_Preview_mesh04" -p "Style09FrontMane_Preview";
	rename -uid "01709376-4CAE-D708-2793-FA95EBC8036C";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape85" -p "Style09FrontMane_Preview_mesh04";
	rename -uid "8AA7C27D-4ABE-531F-A094-0183087B0781";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.65625 0.9375 0.65625
		 0.90625 0.71875 0.90625 0.71875 0.9375 0.65625 0.96875 0.65625 0.9375 0.71875 0.9375
		 0.71875 0.96875 0.71875 0.84375 0.71875 0.90625 0.65625 0.90625 0.65625 0.84375 0.78125
		 0.90625 0.78125 0.84375 0.71875 0.84375 0.71875 0.90625 0.71875 0.9375 0.71875 0.90625
		 0.78125 0.90625 0.78125 0.9375 0.71875 0.96875 0.71875 0.9375 0.78125 0.9375 0.78125
		 0.96875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2.88861012 10.18471241 -1.31969368 2.91993308 7.90288782 -2.18334579
		 3.57988811 9.32971191 -5.92917109 3.54856515 11.61153698 -5.065518856 -0.21050315 11.78552246 -5.66153431
		 -0.17918013 9.5036974 -6.52518654 -0.83913511 8.076873779 -2.77936125 -0.87045813 10.35869789 -1.9157089;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09FrontMane_Preview_mesh05" -p "Style09FrontMane_Preview";
	rename -uid "B00D22C8-4ED6-F20A-1138-1AB11F16B623";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape86" -p "Style09FrontMane_Preview_mesh05";
	rename -uid "69D7E454-485C-D47A-A853-77AF86BC7678";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.859375 0.96875
		 0.859375 0.90625 0.921875 0.90625 0.921875 0.96875 0.796875 0.96875 0.796875 0.90625
		 0.859375 0.90625 0.859375 0.96875 0.921875 0.84375 0.921875 0.90625 0.859375 0.90625
		 0.859375 0.84375 0.984375 0.90625 0.984375 0.84375 0.921875 0.84375 0.921875 0.90625
		 0.921875 0.96875 0.921875 0.90625 0.984375 0.90625 0.984375 0.96875 0.796875 0.90625
		 0.796875 0.84375 0.859375 0.84375 0.859375 0.90625;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  4.16520977 11.58299541 -4.96774673 3.81296849 8.29422283 -3.70620179
		 4.32817125 6.82847786 -7.38345957 4.68041277 10.1172514 -8.64500427 0.28003356 10.32091904 -9.34270191
		 -0.072207786 7.032145977 -8.081156731 -0.58741081 8.49789047 -4.40389967 -0.23516946 11.78666401 -5.66544437;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "BackMane" -p "Mane";
	rename -uid "1FFCD39E-42DE-B1F6-357D-EDB50A5BFBE3";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "BackMane";
	setAttr -l on ".bbRest";
createNode transform -n "Style09BackMane_Preview" -p "BackMane";
	rename -uid "AF810B3A-4B84-A8CA-FA37-528D6FEB85F3";
	setAttr ".t" -type "double3" 0 6 2.45 ;
createNode transform -n "Style09BackMane_Preview_mesh00" -p "Style09BackMane_Preview";
	rename -uid "600CCB6D-47D1-C3DA-EA63-FFADC94C8B85";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape87" -p "Style09BackMane_Preview_mesh00";
	rename -uid "7C6BFCFA-4097-AEE4-73B2-1E8C758B1006";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.265625 0.734375
		 0.265625 0.6875 0.359375 0.6875 0.359375 0.734375 0.265625 0.78125 0.265625 0.734375
		 0.359375 0.734375 0.359375 0.78125 0.484375 0.6875 0.484375 0.78125 0.36413032 0.78125
		 0.36413032 0.6875 0.609375 0.78125 0.609375 0.6875 0.48913032 0.6875 0.48913032 0.78125
		 0.390625 0.6875 0.390625 0.640625 0.51086968 0.640625 0.51086968 0.6875 0.27038032
		 0.6875 0.27038032 0.640625 0.390625 0.640625 0.390625 0.6875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -2.95219421 -6.93200159 -1.88239908 -2.56641817 -5.40868187 -3.95379305
		 -0.58554631 -0.62855828 -0.069535039 -0.97132242 -2.15187788 2.0018591881 -4.29074097 -0.97641009 2.24809933
		 -3.90496516 0.54690957 0.17670532 -5.8858366 -4.23321438 -3.70755291 -6.27161312 -5.7565341 -1.6361587;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09BackMane_Preview_mesh01" -p "Style09BackMane_Preview";
	rename -uid "831C60E1-4F10-F8BC-E477-F9A92CB6AEB6";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape88" -p "Style09BackMane_Preview_mesh01";
	rename -uid "CB36BFDB-457F-67D4-37EC-84872715AADA";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.609375 0.71875
		 0.609375 0.65625 0.671875 0.65625 0.671875 0.71875 0.609375 0.78125 0.609375 0.71875
		 0.671875 0.71875 0.671875 0.78125 0.984375 0.71875 0.984375 0.78125 0.828125 0.78125
		 0.828125 0.71875 0.984375 0.71875 0.984375 0.65625 0.828125 0.65625 0.828125 0.71875
		 0.671875 0.71875 0.671875 0.65625 0.828125 0.65625 0.828125 0.71875 0.671875 0.78125
		 0.671875 0.71875 0.828125 0.71875 0.828125 0.78125;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -2.42818046 -6.25110722 1.90248692 -3.5027144 -8.5357275 -1.67665911
		 -2.56453753 -5.40934801 -3.95393252 -1.49000347 -3.12472773 -0.37478638 -5.36422586 -1.75279367 -0.087389715
		 -6.4387598 -4.037414074 -3.66653585 -7.37693691 -7.16379404 -1.38926256 -6.30240297 -4.87917328 2.18988371;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Style09BackMane_Preview_mesh02" -p "Style09BackMane_Preview";
	rename -uid "490897C5-4058-ED2B-1D3D-DDB0472CC5D6";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape89" -p "Style09BackMane_Preview_mesh02";
	rename -uid "3D77407A-4014-6EC7-F123-8192A3C5AA22";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.015625 0.75 0.015625
		 0.71875 0.09375 0.71875 0.09375 0.75 0.015625 0.78125 0.015625 0.75 0.09375 0.75
		 0.09375 0.78125 0.140625 0.640625 0.140625 0.71875 0.019991875 0.71875 0.019991875
		 0.640625 0.265625 0.71875 0.265625 0.640625 0.14499187 0.640625 0.14499187 0.71875
		 0.09375 0.75 0.09375 0.71875 0.21438313 0.71875 0.21438313 0.75 0.098116875 0.78125
		 0.098116875 0.75 0.21875 0.75 0.21875 0.78125;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.95846814 -2.11595893 2.0036737919 -1.22802651 -2.60045171 0.40720725
		 0.32590884 2.47125292 -1.39432144 0.59546715 2.9557457 0.20214504 -2.73048878 4.055700302 0.42990991
		 -3.000047206879 3.57120752 -1.1665566 -4.55398226 -1.50049686 0.63497216 -4.2844243 -1.016004086 2.23143864;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "Front" -p "Accessories";
	rename -uid "5A447A8B-4C52-2CD7-815E-E1965106CB4F";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Front";
	setAttr -l on ".bbRest" -type "double3" 0.4 -4.125 1.0499999999999989 ;
	setAttr -l on ".bbRest";
createNode joint -n "Nose" -p "Front";
	rename -uid "106561D7-4DBB-EF38-D3A1-E29888BF92E3";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Nose";
	setAttr -l on ".bbRest";
createNode transform -n "Nose_mesh00" -p "Nose";
	rename -uid "69542D09-491E-5BE5-2AE2-EEA382A5227C";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape35" -p "Nose_mesh00";
	rename -uid "129A55CF-49EE-79A6-24A0-E090D0D32DB0";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0859375 0.9765625
		 0.0859375 0.9609375 0.0703125 0.9609375 0.0703125 0.9765625 0.0859375 0.9765625 0.0859375
		 0.9609375 0.0703125 0.9609375 0.0703125 0.9765625 0.06640625 0.9609375 0.06640625
		 0.9765625 0.07421875 0.9765625 0.07421875 0.9609375 0.07421875 0.9765625 0.07421875
		 0.9609375 0.08203125 0.9609375 0.08203125 0.9765625 0.09375 0.9765625 0.09375 0.9609375
		 0.0859375 0.9609375 0.0859375 0.9765625 0.0703125 0.9765625 0.0703125 0.9609375 0.0625
		 0.9609375 0.0625 0.9765625;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.08312539 0 0.11441229 -0.08312539 -1.70000005 0.11441229
		 -0.39599431 -1.70000005 -1.86096442 -0.39599431 0 -1.86096442 -1.28491378 0 -1.72017336
		 -1.28491378 -1.70000005 -1.72017336 -0.97204489 -1.70000005 0.25520331 -0.97204489 0 0.25520331;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Nose_mesh01" -p "Nose";
	rename -uid "D9F0F0E1-4400-0916-D727-76AEF9C0B031";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape36" -p "Nose_mesh01";
	rename -uid "E9C2DC12-41E9-8B3D-2B48-C5ACEFCBD4F2";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0703125 0.9765625
		 0.0703125 0.9609375 0.0859375 0.9609375 0.0859375 0.9765625 0.0703125 0.9765625 0.0703125
		 0.9609375 0.0859375 0.9609375 0.0859375 0.9765625 0.07421875 0.9609375 0.07421875
		 0.9765625 0.06640625 0.9765625 0.06640625 0.9609375 0.08203125 0.9765625 0.08203125
		 0.9609375 0.07421875 0.9609375 0.07421875 0.9765625 0.0859375 0.9765625 0.0859375
		 0.9609375 0.09375 0.9609375 0.09375 0.9765625 0.0625 0.9765625 0.0625 0.9609375 0.0703125
		 0.9609375 0.0703125 0.9765625;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  0.17204489 0 0.25520331 0.17204489 -1.70000005 0.25520331
		 0.48491383 -1.70000005 -1.72017336 0.48491383 0 -1.72017336 -0.40400568 0 -1.86096442
		 -0.40400568 -1.70000005 -1.86096442 -0.7168746 -1.70000005 0.11441229 -0.7168746 0 0.11441229;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "Face" -p "Front";
	rename -uid "449F7E37-4B39-1F4B-9A2C-199E241E3C49";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Face";
	setAttr -l on ".bbRest" -type "double3" -0.4 -2.875 6.15 ;
	setAttr -l on ".bbRest";
createNode joint -n "Emotions" -p "Face";
	rename -uid "1CF60E44-4A3A-1DBA-B368-68B3A49D8F9B";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Emotions";
	setAttr -l on ".bbRest";
createNode joint -n "emot" -p "Emotions";
	rename -uid "F9ADCB98-4D0A-397B-38E3-D49C87E69842";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "emot";
	setAttr -l on ".bbRest";
createNode joint -n "Common" -p "emot";
	rename -uid "E76DBAA5-4925-7320-CE9F-269EF76E13CC";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Common";
	setAttr -l on ".bbRest";
createNode joint -n "CommonFace" -p "Common";
	rename -uid "92FF23C8-4A64-52B4-3624-EEBA3719E65F";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "CommonFace";
	setAttr -l on ".bbRest";
createNode transform -n "CommonFace_mesh02" -p "CommonFace";
	rename -uid "D85E561C-4AEB-2A58-5313-47A478DA506B";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape39" -p "CommonFace_mesh02";
	rename -uid "C6669F28-4D60-8B69-44DA-63ABC5AACA9B";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 1 0.078125 0.984375
		 0.0859375 0.984375 0.0859375 1 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9453125 0.0859375 0.9296875 0.078125 0.9296875 0.078125
		 0.9453125 0.109375 0.9296875 0.109375 0.9296875 0.125 0.9296875 0.125 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -3.79999995 6.30000019 -4.52999973 -3.4000001 6.30000019 -4.52999973
		 -3.4000001 6.30000019 -6.52999973 -3.79999995 6.30000019 -6.52999973 -3.79999995 2.5 -6.52999973
		 -3.4000001 2.5 -6.52999973 -3.4000001 2.5 -4.52999973 -3.79999995 2.5 -4.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "CommonFace_mesh03" -p "CommonFace";
	rename -uid "6012DE28-4CAC-C00D-5EE1-F3AF6E6B875C";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape40" -p "CommonFace_mesh03";
	rename -uid "0349D8DB-4C5C-060D-8CC9-CF96DE54B724";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.00390625 0.515625
		 0.00390625 0.51171875 0 0.51171875 0 0.515625 0.00390625 0.515625 0.00390625 0.51171875
		 0 0.51171875 0 0.515625 0 0.51171875 0 0.515625 0.00390625 0.515625 0.00390625 0.51171875
		 0 0.515625 0 0.51171875 0.00390625 0.51171875 0.00390625 0.515625 0.00390625 0.515625
		 0.00390625 0.51171875 0 0.51171875 0 0.515625 0.00390625 0.515625 0.00390625 0.51171875
		 0 0.51171875 0 0.515625;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  3.5 6.20000076 -4.51999998 3.5 2.5 -4.51999998
		 3.5 2.5 -6.52000046 3.5 6.20000076 -6.52000046 0.5 6.20000076 -6.52000046 0.5 2.5 -6.52000046
		 0.5 2.5 -4.51999998 0.5 6.20000076 -4.51999998;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "CommonFace_mesh04" -p "CommonFace";
	rename -uid "9FAEC8C6-4358-8911-CD97-0B88EA8CD9CD";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape41" -p "CommonFace_mesh04";
	rename -uid "00118496-48FD-29A6-2659-D0B66CE4C3CB";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 1 0.078125 0.984375
		 0.0859375 0.984375 0.0859375 1 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9453125 0.0859375 0.9296875 0.078125 0.9296875 0.078125
		 0.9453125 0.109375 0.9296875 0.109375 0.9296875 0.125 0.9296875 0.125 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -1.93942249 6.58282566 -4.52999973 -1.89761102 6.18501711 -4.52999973
		 -1.89761102 6.18501711 -6.52999973 -1.93942249 6.58282566 -6.52999973 -3.82901406 6.38422155 -6.52999973
		 -3.7872026 5.986413 -6.52999973 -3.7872026 5.986413 -4.52999973 -3.82901406 6.38422155 -4.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "CommonFace_mesh05" -p "CommonFace";
	rename -uid "F20A2ADC-4454-74B0-DE26-1C89DB9CEFB8";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape42" -p "CommonFace_mesh05";
	rename -uid "5FDE2A4B-42F3-B405-721D-718DF342D92E";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 1 0.078125 0.984375
		 0.0859375 0.984375 0.0859375 1 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9453125 0.0859375 0.9296875 0.078125 0.9296875 0.078125
		 0.9453125 0.109375 0.9296875 0.109375 0.9296875 0.125 0.9296875 0.125 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.42537358 6.4408884 -4.52999973 -0.46023586 6.042410851 -4.52999973
		 -0.46023586 6.042410851 -6.52999973 -0.42537358 6.4408884 -6.52999973 -2.019285202 6.58033752 -6.52999973
		 -2.054147482 6.18185997 -6.52999973 -2.054147482 6.18185997 -4.52999973 -2.019285202 6.58033752 -4.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "CommonFace_mesh06" -p "CommonFace";
	rename -uid "FC1F979F-4098-CC86-6781-B6854D5B7E5D";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape43" -p "CommonFace_mesh06";
	rename -uid "D3AF4A21-4BA1-9178-0A78-CC8D911F11ED";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0 0.515625 0 0.51171875
		 0.00390625 0.51171875 0.00390625 0.515625 0 0.515625 0 0.51171875 0.00390625 0.51171875
		 0.00390625 0.515625 0.00390625 0.51171875 0.00390625 0.515625 0 0.515625 0 0.51171875
		 0.00390625 0.515625 0.00390625 0.51171875 0 0.51171875 0 0.515625 0 0.515625 0 0.51171875
		 0.00390625 0.51171875 0.00390625 0.515625 0 0.515625 0 0.51171875 0.00390625 0.51171875
		 0.00390625 0.515625;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.5 6.20000076 -4.51999998 -0.5 2.5 -4.51999998
		 -0.5 2.5 -6.52000046 -0.5 6.20000076 -6.52000046 -3.5 6.20000076 -6.52000046 -3.5 2.5 -6.52000046
		 -3.5 2.5 -4.51999998 -3.5 6.20000076 -4.51999998;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "CommonFace_mesh07" -p "CommonFace";
	rename -uid "ECFB4B85-4777-25F1-E560-E997DB9AE6B5";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape44" -p "CommonFace_mesh07";
	rename -uid "2B27B49C-4B84-D66B-3B0C-8FB385B0AD02";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0859375 1 0.0859375
		 0.984375 0.078125 0.984375 0.078125 1 0.0859375 0.9453125 0.0859375 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125
		 0.0859375 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.0859375 0.9296875 0.0859375
		 0.9453125 0.125 0.9296875 0.125 0.9296875 0.109375 0.9296875 0.109375 0.9296875 0.0859375
		 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  3.82901406 6.38422155 -4.52999973 3.7872026 5.986413 -4.52999973
		 3.7872026 5.986413 -6.52999973 3.82901406 6.38422155 -6.52999973 1.93942249 6.58282566 -6.52999973
		 1.89761102 6.18501711 -6.52999973 1.89761102 6.18501711 -4.52999973 1.93942249 6.58282566 -4.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "CommonFace_mesh08" -p "CommonFace";
	rename -uid "5D5FCBC7-4656-83B2-8001-F5901921C5F0";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape45" -p "CommonFace_mesh08";
	rename -uid "4F385A6D-4E4E-5297-883A-B093505AE714";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0859375 1 0.0859375
		 0.984375 0.078125 0.984375 0.078125 1 0.0859375 0.9453125 0.0859375 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125
		 0.0859375 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.0859375 0.9296875 0.0859375
		 0.9453125 0.125 0.9296875 0.125 0.9296875 0.109375 0.9296875 0.109375 0.9296875 0.0859375
		 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2.019285202 6.58033752 -4.52999973 2.054147482 6.18185997 -4.52999973
		 2.054147482 6.18185997 -6.52999973 2.019285202 6.58033752 -6.52999973 0.42537358 6.4408884 -6.52999973
		 0.46023586 6.042410851 -6.52999973 0.46023586 6.042410851 -4.52999973 0.42537358 6.4408884 -4.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "CommonFace_mesh11" -p "CommonFace";
	rename -uid "5E117985-4289-90A1-C319-74A9BD989FEC";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape48" -p "CommonFace_mesh11";
	rename -uid "ACA16B14-4158-F2CD-C722-F78A0A7926EA";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0859375 1 0.0859375
		 0.984375 0.078125 0.984375 0.078125 1 0.0859375 0.9453125 0.0859375 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125
		 0.0859375 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.0859375 0.9296875 0.0859375
		 0.9453125 0.125 0.9296875 0.125 0.9296875 0.109375 0.9296875 0.109375 0.9296875 0.0859375
		 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  3.79999995 2.5 -4.52999973 3.4000001 2.5 -4.52999973
		 3.4000001 2.5 -6.52999973 3.79999995 2.5 -6.52999973 3.79999995 6.30000019 -6.52999973
		 3.4000001 6.30000019 -6.52999973 3.4000001 6.30000019 -4.52999973 3.79999995 6.30000019 -4.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "leye" -p "CommonFace";
	rename -uid "EA7A3049-4372-B21B-C90A-B595E2E9C015";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "leye";
	setAttr -l on ".bbRest" -type "double3" -1.5 4.3999999999999986 -6.6 ;
	setAttr -l on ".bbRest";
createNode transform -n "leye_mesh00" -p "leye";
	rename -uid "2B95B0EE-4EAC-2F98-BA23-15B2CECA5E73";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape49" -p "leye_mesh00";
	rename -uid "7789227E-417B-4AE7-D27D-31A154267EC1";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.00012207031 0.49987793
		 0.00012207031 0.47668457 0.01550293 0.47668457 0.01550293 0.49987793 0.03137207 0.49987793
		 0.03137207 0.47668457 0.04675293 0.47668457 0.04675293 0.49987793 0.03112793 0.50012207
		 0.03112793 0.51550293 0.01574707 0.51550293 0.01574707 0.50012207 0.04675293 0.51550293
		 0.04675293 0.50012207 0.03137207 0.50012207 0.03137207 0.51550293 0.04699707 0.49987793
		 0.04699707 0.47668457 0.06237793 0.47668457 0.06237793 0.49987793 0.01574707 0.49987793
		 0.01574707 0.47668457 0.03112793 0.47668457 0.03112793 0.49987793;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  1 1.60000002 2.069999695 1 -1.39999998 2.069999695
		 1 -1.39999998 0.070000269 1 1.60000002 0.070000269 -1 1.60000002 0.070000269 -1 -1.39999998 0.070000269
		 -1 -1.39999998 2.069999695 -1 1.60000002 2.069999695;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "leye_mesh01" -p "leye";
	rename -uid "12A6E709-41C2-23BC-9407-54B7E4334829";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape50" -p "leye_mesh01";
	rename -uid "13480F88-4804-9AF0-3631-718C69D087FA";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.01171875 0.50390625
		 0.01171875 0.5 0.015625 0.5 0.015625 0.50390625 0.01171875 0.50390625 0.01171875
		 0.5 0.015625 0.5 0.015625 0.50390625 0.015625 0.515625 0.015625 0.53125 0.015625
		 0.53125 0.015625 0.515625 0.015625 0.53125 0.015625 0.515625 0.015625 0.515625 0.015625
		 0.53125 0.03125 0.515625 0.03125 0.5078125 0.03125 0.5078125 0.03125 0.515625 0.01171875
		 0.50390625 0.01171875 0.5 0.015625 0.5 0.015625 0.50390625;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.5 0.1 2.059999943 -0.5 -0.89999998 2.059999943
		 -0.5 -0.89999998 0.06000004 -0.5 0.1 0.06000004 -1 0.1 0.06000004 -1 -0.89999998 0.06000004
		 -1 -0.89999998 2.059999943 -1 0.1 2.059999943;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "leye_mesh02" -p "leye";
	rename -uid "C649D930-4CEB-3DDE-5B5A-B0816E39FED0";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape51" -p "leye_mesh02";
	rename -uid "F508202A-4FF5-D993-0693-4AA8D33F827C";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0625 0.5 0.0625
		 0.4921875 0.0703125 0.4921875 0.0703125 0.5 0.0625 0.5 0.0625 0.4921875 0.0703125
		 0.4921875 0.0703125 0.5 0.0703125 0.4921875 0.0703125 0.5 0.0625 0.5 0.0625 0.4921875
		 0.0703125 0.5 0.0703125 0.4921875 0.0625 0.4921875 0.0625 0.5 0.0625 0.5 0.0625 0.4921875
		 0.0703125 0.4921875 0.0703125 0.5 0.0625 0.5 0.0625 0.4921875 0.0703125 0.4921875
		 0.0703125 0.5;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.10000002 1.39999926 1.049999833 -0.10000002 0.39999923 1.049999833
		 -0.10000002 0.39999923 0.049999811 -0.10000002 1.39999926 0.049999811 -0.9000001 1.39999926 0.049999811
		 -0.9000001 0.39999923 0.049999811 -0.9000001 0.39999923 1.049999833 -0.9000001 1.39999926 1.049999833;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "leye_mesh03" -p "leye";
	rename -uid "E68F8C07-4805-F812-C6F6-C68EA9DCB164";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape52" -p "leye_mesh03";
	rename -uid "5F88CE84-4112-5DB2-705D-AD8569C549D3";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0625 0.5 0.0625
		 0.4921875 0.0703125 0.4921875 0.0703125 0.5 0.0625 0.5 0.0625 0.4921875 0.0703125
		 0.4921875 0.0703125 0.5 0.0703125 0.4921875 0.0703125 0.5 0.0625 0.5 0.0625 0.4921875
		 0.0703125 0.5 0.0703125 0.4921875 0.0625 0.4921875 0.0625 0.5 0.0625 0.5 0.0625 0.4921875
		 0.0703125 0.4921875 0.0703125 0.5 0.0625 0.5 0.0625 0.4921875 0.0703125 0.4921875
		 0.0703125 0.5;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  0.5 0.60000002 1.049999833 0.5 0.1 1.049999833
		 0.5 0.1 0.049999811 0.5 0.60000002 0.049999811 0.10000002 0.60000002 0.049999811
		 0.10000002 0.1 0.049999811 0.10000002 0.1 1.049999833 0.10000002 0.60000002 1.049999833;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "leye_mesh04" -p "leye";
	rename -uid "AA82F73E-42C1-EA2B-7D6B-89AFA1255FAA";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape53" -p "leye_mesh04";
	rename -uid "F2DC8A1E-4122-8F9A-7767-A4AE8483F3A9";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.06262207 0.94519043
		 0.06262207 0.92980957 0.07800293 0.92980957 0.07800293 0.94519043 0.08605957 0.94519043
		 0.08605957 0.92980957 0.10144043 0.92980957 0.10144043 0.94519043 0.08581543 0.94543457
		 0.08581543 0.96081543 0.07824707 0.96081543 0.07824707 0.94543457 0.09362793 0.96081543
		 0.09362793 0.94543457 0.08605957 0.94543457 0.08605957 0.96081543 0.10168457 0.94519043
		 0.10168457 0.92980957 0.10925293 0.92980957 0.10925293 0.94519043 0.07824707 0.94519043
		 0.07824707 0.92980957 0.08581543 0.92980957 0.08581543 0.94519043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  1 1.10000002 2.059999943 1 -0.89999998 2.059999943
		 1 -0.89999998 0.06000004 1 1.10000002 0.06000004 -0.5 1.10000002 0.06000004 -0.5 -0.89999998 0.06000004
		 -0.5 -0.89999998 2.059999943 -0.5 1.10000002 2.059999943;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "reye" -p "CommonFace";
	rename -uid "7DC10136-405D-CBF0-5E6D-4CBCAA516438";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "reye";
	setAttr -l on ".bbRest" -type "double3" 1.3 4.6000000000000014 -6.5 ;
	setAttr -l on ".bbRest";
createNode transform -n "reye_mesh00" -p "reye";
	rename -uid "70877705-4BD5-CCB7-535B-0EB2ACEE9EEF";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape54" -p "reye_mesh00";
	rename -uid "36B3330F-41D2-5C48-CFFA-74A7746668BC";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.06262207 0.94519043
		 0.06262207 0.92980957 0.07800293 0.92980957 0.07800293 0.94519043 0.08605957 0.94519043
		 0.08605957 0.92980957 0.10144043 0.92980957 0.10144043 0.94519043 0.08581543 0.94543457
		 0.08581543 0.96081543 0.07824707 0.96081543 0.07824707 0.94543457 0.09362793 0.96081543
		 0.09362793 0.94543457 0.08605957 0.94543457 0.08605957 0.96081543 0.10168457 0.94519043
		 0.10168457 0.92980957 0.10925293 0.92980957 0.10925293 0.94519043 0.07824707 0.94519043
		 0.07824707 0.92980957 0.08581543 0.92980957 0.08581543 0.94519043;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  0.69999999 0.89999998 1.96000004 0.69999999 -1.10000002 1.96000004
		 0.69999999 -1.10000002 -0.039999962 0.69999999 0.89999998 -0.039999962 -0.80000001 0.89999998 -0.039999962
		 -0.80000001 -1.10000002 -0.039999962 -0.80000001 -1.10000002 1.96000004 -0.80000001 0.89999998 1.96000004;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces"
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "reye_mesh01" -p "reye";
	rename -uid "8B3C82A1-4E9D-0171-E819-48846AA956F9";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape55" -p "reye_mesh01";
	rename -uid "D214BD4B-4B5C-4F62-BAE5-9489BEB0C5EC";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0703125 0.5 0.0703125
		 0.4921875 0.0625 0.4921875 0.0625 0.5 0.0703125 0.5 0.0703125 0.4921875 0.0625 0.4921875
		 0.0625 0.5 0.0625 0.4921875 0.0625 0.5 0.0703125 0.5 0.0703125 0.4921875 0.0625 0.5
		 0.0625 0.4921875 0.0703125 0.4921875 0.0703125 0.5 0.0703125 0.5 0.0703125 0.4921875
		 0.0625 0.4921875 0.0625 0.5 0.0703125 0.5 0.0703125 0.4921875 0.0625 0.4921875 0.0625
		 0.5;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  0.59999996 0.40000001 0.94999981 0.59999996 -0.1 0.94999981
		 0.59999996 -0.1 -0.050000191 0.59999996 0.40000001 -0.050000191 0.2 0.40000001 -0.050000191
		 0.2 -0.1 -0.050000191 0.2 -0.1 0.94999981 0.2 0.40000001 0.94999981;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "reye_mesh02" -p "reye";
	rename -uid "64F68C43-49A5-D4C8-FF54-FB85D8E214D7";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape56" -p "reye_mesh02";
	rename -uid "C666EE16-4E10-B201-9A1D-5E87618BCBB7";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0703125 0.5 0.0703125
		 0.4921875 0.0625 0.4921875 0.0625 0.5 0.0703125 0.5 0.0703125 0.4921875 0.0625 0.4921875
		 0.0625 0.5 0.0625 0.4921875 0.0625 0.5 0.0703125 0.5 0.0703125 0.4921875 0.0625 0.5
		 0.0625 0.4921875 0.0703125 0.4921875 0.0703125 0.5 0.0703125 0.5 0.0703125 0.4921875
		 0.0625 0.4921875 0.0625 0.5 0.0703125 0.5 0.0703125 0.4921875 0.0625 0.4921875 0.0625
		 0.5;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  0.099999979 1.19999921 0.94999981 0.099999979 0.19999924 0.94999981
		 0.099999979 0.19999924 -0.050000191 0.099999979 1.19999921 -0.050000191 -0.69999999 1.19999921 -0.050000191
		 -0.69999999 0.19999924 -0.050000191 -0.69999999 0.19999924 0.94999981 -0.69999999 1.19999921 0.94999981;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "reye_mesh03" -p "reye";
	rename -uid "FE1F99C8-4E47-D1A5-41A3-2981633BA0C0";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape57" -p "reye_mesh03";
	rename -uid "AA572272-4198-5532-0E4C-FD849B17F642";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.00012207031 0.49987793
		 0.00012207031 0.47668457 0.01550293 0.47668457 0.01550293 0.49987793 0.03137207 0.49987793
		 0.03137207 0.47668457 0.04675293 0.47668457 0.04675293 0.49987793 0.03112793 0.50012207
		 0.03112793 0.51550293 0.01574707 0.51550293 0.01574707 0.50012207 0.04675293 0.51550293
		 0.04675293 0.50012207 0.03137207 0.50012207 0.03137207 0.51550293 0.04699707 0.49987793
		 0.04699707 0.47668457 0.06237793 0.47668457 0.06237793 0.49987793 0.01574707 0.49987793
		 0.01574707 0.47668457 0.03112793 0.47668457 0.03112793 0.49987793;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  1.20000005 1.39999998 1.96999979 1.20000005 -1.60000002 1.96999979
		 1.20000005 -1.60000002 -0.029999733 1.20000005 1.39999998 -0.029999733 -0.80000001 1.39999998 -0.029999733
		 -0.80000001 -1.60000002 -0.029999733 -0.80000001 -1.60000002 1.96999979 -0.80000001 1.39999998 1.96999979;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "reye_mesh04" -p "reye";
	rename -uid "AC02AA2D-4582-99C7-89C4-99871D0F5D06";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape58" -p "reye_mesh04";
	rename -uid "7E962810-4F50-0CAA-0310-7B97722149FA";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.015625 0.50390625
		 0.015625 0.5 0.01171875 0.5 0.01171875 0.50390625 0.015625 0.50390625 0.015625 0.5
		 0.01171875 0.5 0.01171875 0.50390625 0.015625 0.515625 0.015625 0.53125 0.015625
		 0.53125 0.015625 0.515625 0.015625 0.53125 0.015625 0.515625 0.015625 0.515625 0.015625
		 0.53125 0.03125 0.515625 0.03125 0.5078125 0.03125 0.5078125 0.03125 0.515625 0.015625
		 0.50390625 0.015625 0.5 0.01171875 0.5 0.01171875 0.50390625;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  1.20000005 -0.1 1.96000004 1.20000005 -1.10000002 1.96000004
		 1.20000005 -1.10000002 -0.039999962 1.20000005 -0.1 -0.039999962 0.69999999 -0.1 -0.039999962
		 0.69999999 -1.10000002 -0.039999962 0.69999999 -1.10000002 1.96000004 0.69999999 -0.1 1.96000004;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "CommonFace_mesh00" -p "CommonFace";
	rename -uid "BAFB28DC-4393-3112-D29D-C8AB3EDB550D";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape59" -p "CommonFace_mesh00";
	rename -uid "9F01642A-42FE-378C-1415-48BF824D493C";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 1 0.078125 0.984375
		 0.0859375 0.984375 0.0859375 1 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9453125 0.0859375 0.9296875 0.078125 0.9296875 0.078125
		 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875
		 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -3.5 5.79999924 -6.45499992 -3.5 5.39999962 -6.45499992
		 -3.5 5.39999962 -6.52999973 -3.5 5.79999924 -6.52999973 -4.5 5.79999924 -6.52999973
		 -4.5 5.39999962 -6.52999973 -4.5 5.39999962 -6.45499992 -4.5 5.79999924 -6.45499992;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "CommonFace_mesh01" -p "CommonFace";
	rename -uid "59C85ADA-4C91-D078-1F47-CAB9EE448567";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape60" -p "CommonFace_mesh01";
	rename -uid "46F4A45D-4673-AB5C-9460-5C8AF6C9AC03";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 1 0.078125 0.984375
		 0.0859375 0.984375 0.0859375 1 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9453125 0.0859375 0.9296875 0.078125 0.9296875 0.078125
		 0.9453125 0.078125 0.9453125 0.078125 0.9296875 0.0859375 0.9296875 0.0859375 0.9453125
		 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -3.5 4.79999924 -6.45499992 -3.5 4.39999962 -6.45499992
		 -3.5 4.39999962 -6.52999973 -3.5 4.79999924 -6.52999973 -4.5 4.79999924 -6.52999973
		 -4.5 4.39999962 -6.52999973 -4.5 4.39999962 -6.45499992 -4.5 4.79999924 -6.45499992;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "CommonFace_mesh09" -p "CommonFace";
	rename -uid "05A4F9EE-4728-7977-5F8A-D9AEE252AF4A";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape61" -p "CommonFace_mesh09";
	rename -uid "C0A13F58-4007-B1BD-C9E8-90999B0C2FDB";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0859375 1 0.0859375
		 0.984375 0.078125 0.984375 0.078125 1 0.0859375 0.9453125 0.0859375 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125
		 0.0859375 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.0859375 0.9296875 0.0859375
		 0.9453125 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875
		 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  4.5 5.79999924 -6.45499992 4.5 5.39999962 -6.45499992
		 4.5 5.39999962 -6.52999973 4.5 5.79999924 -6.52999973 3.5 5.79999924 -6.52999973
		 3.5 5.39999962 -6.52999973 3.5 5.39999962 -6.45499992 3.5 5.79999924 -6.45499992;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "CommonFace_mesh10" -p "CommonFace";
	rename -uid "59F5FA7F-48E8-681F-9100-6EA827142570";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape62" -p "CommonFace_mesh10";
	rename -uid "11E9CD3F-4B31-B68D-9340-89BCD978ABFD";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0859375 1 0.0859375
		 0.984375 0.078125 0.984375 0.078125 1 0.0859375 0.9453125 0.0859375 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125
		 0.0859375 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.0859375 0.9296875 0.0859375
		 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875 0.078125 0.9296875 0.078125 0.9453125
		 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  4.5 4.79999924 -6.45499992 4.5 4.39999962 -6.45499992
		 4.5 4.39999962 -6.52999973 4.5 4.79999924 -6.52999973 3.5 4.79999924 -6.52999973
		 3.5 4.39999962 -6.52999973 3.5 4.39999962 -6.45499992 3.5 4.79999924 -6.45499992;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "Smeile" -p "Common";
	rename -uid "9165D5A9-44D4-CA97-0546-A9BECD94DE99";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "Smeile";
	setAttr -l on ".bbRest";
createNode transform -n "Smeile_mesh00" -p "Smeile";
	rename -uid "729F47F9-4D56-0569-2039-3B9E45E63810";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape90" -p "Smeile_mesh00";
	rename -uid "C3E9BC76-499D-4F0E-7CD4-CCAFB8889D62";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 1 0.078125 0.984375
		 0.0859375 0.984375 0.0859375 1 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9453125 0.0859375 0.9296875 0.078125 0.9296875 0.078125
		 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875
		 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  4.11388588 3.291152 -6.52999973 4.10690498 2.89121294 -6.52999973
		 4.10690498 2.89121294 -6.55499983 4.11388588 3.291152 -6.55499983 3.11403799 3.30860448 -6.55499983
		 3.10705709 2.90866518 -6.55499983 3.10705709 2.90866518 -6.52999973 3.11403799 3.30860448 -6.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Smeile_mesh01" -p "Smeile";
	rename -uid "27A0701E-4F1E-8F14-F2B9-5F986152885A";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape91" -p "Smeile_mesh01";
	rename -uid "22231789-42CD-C8BA-4D5D-53A2A2A41567";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0859375 1 0.0859375
		 0.984375 0.078125 0.984375 0.078125 1 0.0859375 0.9453125 0.0859375 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125
		 0.0859375 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.0859375 0.9296875 0.0859375
		 0.9453125 0.125 0.9296875 0.125 0.9296875 0.109375 0.9296875 0.109375 0.9296875 0.0859375
		 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  3.11928415 5.58870697 -6.42999983 3.12277484 5.18872213 -6.42999983
		 3.12277484 5.18872213 -6.55499983 3.11928415 5.58870697 -6.55499983 0.76937366 5.56819963 -6.55499983
		 0.77286428 5.1682148 -6.55499983 0.77286428 5.1682148 -6.42999983 0.76937366 5.56819963 -6.42999983;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Smeile_mesh02" -p "Smeile";
	rename -uid "2FF081E4-4F24-19EF-61BB-1193C8AC1955";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape92" -p "Smeile_mesh02";
	rename -uid "9B5C35DF-43C9-F64E-8ABA-E695945EDA86";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0859375 1 0.0859375
		 0.984375 0.078125 0.984375 0.078125 1 0.0859375 0.9453125 0.0859375 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125
		 0.0859375 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.0859375 0.9296875 0.0859375
		 0.9453125 0.125 0.9296875 0.125 0.9296875 0.109375 0.9296875 0.109375 0.9296875 0.0859375
		 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  3.5 2.9000001 -4.52999973 3.099999905 2.9000001 -4.52999973
		 3.099999905 2.9000001 -6.55499983 3.5 2.9000001 -6.55499983 3.5 5.2249999 -6.55499983
		 3.099999905 5.2249999 -6.55499983 3.099999905 5.2249999 -4.52999973 3.5 5.2249999 -4.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Smeile_mesh03" -p "Smeile";
	rename -uid "901E181B-4C66-0AD1-628F-E687CB5F55D3";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape93" -p "Smeile_mesh03";
	rename -uid "1C0F6EFB-4A38-324A-D3F7-DA9DECC82B64";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0859375 1 0.0859375
		 0.984375 0.078125 0.984375 0.078125 1 0.0859375 0.9453125 0.0859375 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125
		 0.0859375 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.0859375 0.9296875 0.0859375
		 0.9453125 0.125 0.9296875 0.125 0.9296875 0.109375 0.9296875 0.109375 0.9296875 0.0859375
		 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  0.79999995 3.10000014 -4.52999973 0.39999998 3.099999905 -4.52999973
		 0.39999998 3.099999905 -6.55499983 0.79999995 3.10000014 -6.55499983 0.79999995 5.19999981 -6.55499983
		 0.39999998 5.19999981 -6.55499983 0.39999998 5.19999981 -4.52999973 0.79999995 5.19999981 -4.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Smeile_mesh04" -p "Smeile";
	rename -uid "39F89BD2-4E0F-9DBE-91CE-599950BBDA66";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape94" -p "Smeile_mesh04";
	rename -uid "60C26B20-4AE3-9C51-4A9D-4B98523FA306";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 1 0.078125 0.984375
		 0.0859375 0.984375 0.0859375 1 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9453125 0.0859375 0.9296875 0.078125 0.9296875 0.078125
		 0.9453125 0.109375 0.9296875 0.109375 0.9296875 0.125 0.9296875 0.125 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -3.5 5.2249999 -4.52999973 -3.099999905 5.2249999 -4.52999973
		 -3.099999905 5.2249999 -6.55499983 -3.5 5.2249999 -6.55499983 -3.5 2.9000001 -6.55499983
		 -3.099999905 2.9000001 -6.55499983 -3.099999905 2.9000001 -4.52999973 -3.5 2.9000001 -4.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Smeile_mesh05" -p "Smeile";
	rename -uid "4DA36BAA-4F5E-7528-0B99-E5AF551C6DC9";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape95" -p "Smeile_mesh05";
	rename -uid "06FEBE30-4907-5636-C398-46A8470CDE1E";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 1 0.078125 0.984375
		 0.0859375 0.984375 0.0859375 1 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9453125 0.0859375 0.9296875 0.078125 0.9296875 0.078125
		 0.9453125 0.109375 0.9296875 0.109375 0.9296875 0.125 0.9296875 0.125 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.86937004 5.56907225 -6.42999983 -0.87286061 5.16908741 -6.42999983
		 -0.87286061 5.16908741 -6.55499983 -0.86937004 5.56907225 -6.55499983 -3.11928415 5.58870697 -6.55499983
		 -3.12277484 5.18872213 -6.55499983 -3.12277484 5.18872213 -6.42999983 -3.11928415 5.58870697 -6.42999983;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Smeile_mesh06" -p "Smeile";
	rename -uid "033039BA-4070-FB48-4B63-B88B4A6A0903";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape96" -p "Smeile_mesh06";
	rename -uid "9EF985CD-43E0-8615-AA22-95879E18542B";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0859375 1 0.0859375
		 0.984375 0.078125 0.984375 0.078125 1 0.0859375 0.9453125 0.0859375 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125
		 0.0859375 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.0859375 0.9296875 0.0859375
		 0.9453125 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875
		 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -3.11403799 3.30860448 -6.52999973 -3.10705709 2.90866518 -6.52999973
		 -3.10705709 2.90866518 -6.55499983 -3.11403799 3.30860448 -6.55499983 -4.11388588 3.291152 -6.55499983
		 -4.10690498 2.89121294 -6.55499983 -4.10690498 2.89121294 -6.52999973 -4.11388588 3.291152 -6.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Smeile_mesh07" -p "Smeile";
	rename -uid "7C0C42F4-4D13-0453-FE91-B19E5C40E985";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape97" -p "Smeile_mesh07";
	rename -uid "D83FE5C5-498F-9AC6-E1BD-EFB10D409CE9";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 1 0.078125 0.984375
		 0.0859375 0.984375 0.0859375 1 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9453125 0.0859375 0.9296875 0.078125 0.9296875 0.078125
		 0.9453125 0.109375 0.9296875 0.109375 0.9296875 0.125 0.9296875 0.125 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.89999998 5.19999981 -4.52999973 -0.49999997 5.19999981 -4.52999973
		 -0.49999997 5.19999981 -6.55499983 -0.89999998 5.19999981 -6.55499983 -0.89999998 3.10000014 -6.55499983
		 -0.49999997 3.099999905 -6.55499983 -0.49999997 3.099999905 -4.52999973 -0.89999998 3.10000014 -4.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode joint -n "close" -p "Common";
	rename -uid "1D0F5124-4E48-939A-4AB1-998284EA4C2A";
	addAttr -ci true -sn "bbBone" -ln "bbBone" -dt "string";
	addAttr -ci true -sn "bbRest" -ln "bbRest" -at "double3" -nc 3;
	addAttr -ci true -sn "bbRestX" -ln "bbRestX" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestY" -ln "bbRestY" -at "double" -p "bbRest";
	addAttr -ci true -sn "bbRestZ" -ln "bbRestZ" -at "double" -p "bbRest";
	setAttr ".ssc" no;
	setAttr ".ds" 2;
	setAttr -l on ".bbBone" -type "string" "close";
	setAttr -l on ".bbRest";
createNode transform -n "close_mesh00" -p "close";
	rename -uid "8CA68E1F-4F40-A715-B70B-AAB70AC03DF8";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape98" -p "close_mesh00";
	rename -uid "8E10E227-4BE4-348A-8CB6-0AB8029CE40A";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 1 0.078125 0.984375
		 0.0859375 0.984375 0.0859375 1 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9453125 0.0859375 0.9296875 0.078125 0.9296875 0.078125
		 0.9453125 0.078125 0.9453125 0.078125 0.9296875 0.0859375 0.9296875 0.0859375 0.9453125
		 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -2.89779806 3.27573824 -6.52999973 -3.16022158 2.9738543 -6.52999973
		 -3.16022158 2.9738543 -6.55499983 -2.89779806 3.27573824 -6.55499983 -3.65250754 3.93179727 -6.55499983
		 -3.91493106 3.62991333 -6.55499983 -3.91493106 3.62991333 -6.52999973 -3.65250754 3.93179727 -6.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "close_mesh01" -p "close";
	rename -uid "8FF3DCD8-4AD2-4A51-DAD8-3FA01831BE7E";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape99" -p "close_mesh01";
	rename -uid "3555379C-4511-4725-1D38-C39996EFB661";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 1 0.078125 0.984375
		 0.0859375 0.984375 0.0859375 1 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9453125 0.0859375 0.9296875 0.078125 0.9296875 0.078125
		 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875
		 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -2.35674405 3.11637592 -6.52999973 -2.69221234 2.89852023 -6.52999973
		 -2.69221234 2.89852023 -6.55499983 -2.35674405 3.11637592 -6.55499983 -2.90138316 3.95504642 -6.55499983
		 -3.23685122 3.73719096 -6.55499983 -3.23685122 3.73719096 -6.52999973 -2.90138316 3.95504642 -6.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "close_mesh02" -p "close";
	rename -uid "C3A643A5-44AB-912B-9E7F-3F9ED43287EC";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape100" -p "close_mesh02";
	rename -uid "8F970A86-4D54-B47E-8F0E-DEA089449971";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 1 0.078125 0.984375
		 0.0859375 0.984375 0.0859375 1 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125
		 0.078125 0.9296875 0.0859375 0.9453125 0.0859375 0.9296875 0.078125 0.9296875 0.078125
		 0.9453125 0.109375 0.9296875 0.109375 0.9296875 0.125 0.9296875 0.125 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  -0.51941758 3.25816417 -6.42999983 -0.52290821 2.85817933 -6.42999983
		 -0.52290821 2.85817933 -6.55499983 -0.51941758 3.25816417 -6.55499983 -3.81929183 3.28696156 -6.55499983
		 -3.82278252 2.88697696 -6.55499983 -3.82278252 2.88697696 -6.42999983 -3.81929183 3.28696156 -6.42999983;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "close_mesh03" -p "close";
	rename -uid "D92CA203-4AA3-FCA1-28DF-318B4F177A90";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape101" -p "close_mesh03";
	rename -uid "D7273E3A-41C6-3A38-871F-F8A4AE3972E1";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0859375 1 0.0859375
		 0.984375 0.078125 0.984375 0.078125 1 0.0859375 0.9453125 0.0859375 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125
		 0.0859375 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.0859375 0.9296875 0.0859375
		 0.9453125 0.0859375 0.9453125 0.0859375 0.9296875 0.078125 0.9296875 0.078125 0.9453125
		 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  3.65250754 3.93179727 -6.52999973 3.91493106 3.62991333 -6.52999973
		 3.91493106 3.62991333 -6.55499983 3.65250754 3.93179727 -6.55499983 2.89779806 3.27573824 -6.55499983
		 3.16022158 2.9738543 -6.55499983 3.16022158 2.9738543 -6.52999973 2.89779806 3.27573824 -6.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "close_mesh04" -p "close";
	rename -uid "11ECEA6D-4F64-417B-F22A-9AB70710E7F1";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape102" -p "close_mesh04";
	rename -uid "C626D411-4634-6EC2-7D7B-FB8C6A11C220";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0859375 1 0.0859375
		 0.984375 0.078125 0.984375 0.078125 1 0.0859375 0.9453125 0.0859375 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125
		 0.0859375 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.0859375 0.9296875 0.0859375
		 0.9453125 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875
		 0.0859375 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  2.90138316 3.95504642 -6.52999973 3.23685122 3.73719096 -6.52999973
		 3.23685122 3.73719096 -6.55499983 2.90138316 3.95504642 -6.55499983 2.35674405 3.11637592 -6.55499983
		 2.69221234 2.89852023 -6.55499983 2.69221234 2.89852023 -6.52999973 2.35674405 3.11637592 -6.52999973;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "close_mesh05" -p "close";
	rename -uid "8EDCDD1A-4ADB-4BA0-4CB0-35AA041EA938";
	setAttr ".ovdt" 2;
	setAttr ".ove" yes;
createNode mesh -n "polySurfaceShape103" -p "close_mesh05";
	rename -uid "12D3D903-42D0-C4CF-8DE6-688AA5A70FDF";
	setAttr -k off ".v";
	setAttr ".vir" yes;
	setAttr ".vif" yes;
	setAttr ".uvst[0].uvsn" -type "string" "map1";
	setAttr -s 24 ".uvst[0].uvsp[0:23]" -type "float2" 0.0859375 1 0.0859375
		 0.984375 0.078125 0.984375 0.078125 1 0.0859375 0.9453125 0.0859375 0.9296875 0.078125
		 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.078125 0.9453125 0.0859375 0.9453125
		 0.0859375 0.9296875 0.078125 0.9453125 0.078125 0.9296875 0.0859375 0.9296875 0.0859375
		 0.9453125 0.125 0.9296875 0.125 0.9296875 0.109375 0.9296875 0.109375 0.9296875 0.0859375
		 0.9296875 0.0859375 0.9453125 0.078125 0.9453125 0.078125 0.9296875;
	setAttr ".cuvs" -type "string" "map1";
	setAttr ".dcc" -type "string" "Diffuse";
	setAttr ".covm[0]"  0 1 1;
	setAttr ".cdvm[0]"  0 1 1;
	setAttr -s 8 ".vt[0:7]"  3.81929183 3.28696156 -6.42999983 3.82278252 2.88697696 -6.42999983
		 3.82278252 2.88697696 -6.55499983 3.81929183 3.28696156 -6.55499983 0.51941758 3.25816417 -6.55499983
		 0.52290821 2.85817933 -6.55499983 0.52290821 2.85817933 -6.42999983 0.51941758 3.25816417 -6.42999983;
	setAttr -s 12 ".ed[0:11]"  0 1 0 1 2 0 2 3 0 3 0 0 4 5 0 5 6 0 6 7 0
		 7 4 0 7 0 0 3 4 0 5 2 0 1 6 0;
	setAttr -s 6 -ch 24 ".fc[0:5]" -type "polyFaces" 
		f 4 0 1 2 3
		mu 0 4 0 1 2 3
		f 4 4 5 6 7
		mu 0 4 4 5 6 7
		f 4 -8 8 -4 9
		mu 0 4 8 9 10 11
		f 4 -6 10 -2 11
		mu 0 4 12 13 14 15
		f 4 -7 -12 -1 -9
		mu 0 4 16 17 18 19
		f 4 -3 -11 -5 -10
		mu 0 4 20 21 22 23;
	setAttr ".cd" -type "dataPolyComponent" Index_Data Edge 0 ;
	setAttr ".cvd" -type "dataPolyComponent" Index_Data Vertex 0 ;
	setAttr ".pd[0]" -type "dataPolyComponent" Index_Data UV 0 ;
	setAttr ".hfd" -type "dataPolyComponent" Index_Data Face 0 ;
	setAttr ".ndt" 0;
createNode transform -n "Controls" -p "Mare_Rig";
	rename -uid "59627516-4512-368D-5691-598BA7BECEF7";
createNode transform -n "Root_ZERO" -p "Controls";
	rename -uid "8DC68138-4B2A-AD23-5D27-2A959776A862";
	setAttr ".t" -type "double3" 0 0 2 ;
createNode transform -n "Root_CTRL" -p "Root_ZERO";
	rename -uid "AE8693B4-4DAF-1FA5-B88E-BCA5931C3379";
createNode nurbsCurve -n "Root_CTRLShape" -p "Root_CTRL";
	rename -uid "0172B793-4E44-69B5-0103-C3B9E088A30C";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 17;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		13 -0.10000000000000001 0
		12.750208645241996 -0.10000000000000001 2.5361741862096672
		12.010433922646728 -0.10000000000000001 4.9748846207461668
		10.809104959933087 -0.10000000000000001 7.2224130292548283
		9.1923881554251192 -0.10000000000000001 9.1923881554251192
		7.2224130292548301 -0.10000000000000001 10.809104959933087
		4.9748846207461677 -0.10000000000000001 12.010433922646728
		2.5361741862096685 -0.10000000000000001 12.750208645241996
		7.9602041944577955e-16 -0.10000000000000001 13
		-2.5361741862096663 -0.10000000000000001 12.750208645241996
		-4.9748846207461668 -0.10000000000000001 12.010433922646728
		-7.2224130292548256 -0.10000000000000001 10.809104959933089
		-9.1923881554251174 -0.10000000000000001 9.1923881554251192
		-10.809104959933089 -0.10000000000000001 7.2224130292548283
		-12.010433922646728 -0.10000000000000001 4.9748846207461686
		-12.750208645241996 -0.10000000000000001 2.5361741862096721
		-13 -0.10000000000000001 1.5920408388915591e-15
		-12.750208645241996 -0.10000000000000001 -2.5361741862096685
		-12.01043392264673 -0.10000000000000001 -4.9748846207461659
		-10.809104959933091 -0.10000000000000001 -7.2224130292548256
		-9.1923881554251192 -0.10000000000000001 -9.1923881554251174
		-7.2224130292548283 -0.10000000000000001 -10.809104959933087
		-4.9748846207461748 -0.10000000000000001 -12.010433922646724
		-2.5361741862096725 -0.10000000000000001 -12.750208645241994
		-2.3880612583373385e-15 -0.10000000000000001 -13
		2.5361741862096681 -0.10000000000000001 -12.750208645241996
		4.9748846207461703 -0.10000000000000001 -12.010433922646726
		7.2224130292548239 -0.10000000000000001 -10.809104959933091
		9.1923881554251157 -0.10000000000000001 -9.1923881554251192
		10.809104959933087 -0.10000000000000001 -7.2224130292548283
		12.010433922646724 -0.10000000000000001 -4.9748846207461748
		12.750208645241994 -0.10000000000000001 -2.5361741862096734
		13 -0.10000000000000001 -3.1840816777831182e-15
		;
createNode transform -n "Body_ZERO" -p "Root_CTRL";
	rename -uid "7465156D-4366-CDE0-7750-1EA56BB5F2E3";
	setAttr ".t" -type "double3" 0 14 -2 ;
createNode transform -n "Body_CTRL" -p "Body_ZERO";
	rename -uid "8F210E6B-4EF7-81A7-54C7-3A9AB9E6831D";
	addAttr -ci true -k true -sn "wingPose" -ln "wingPose" -min 0 -max 1 -en "Open:Folded" 
		-at "enum";
	addAttr -ci true -k true -sn "showHair" -ln "showHair" -min 0 -max 1 -at "bool";
	addAttr -ci true -k true -sn "showHorn" -ln "showHorn" -dv 1 -min 0 -max 1 -at "bool";
	addAttr -ci true -k true -sn "showWings" -ln "showWings" -dv 1 -min 0 -max 1 -at "bool";
	setAttr -k on ".wingPose";
	setAttr -k on ".showHair";
	setAttr -k on ".showHorn";
	setAttr -k on ".showWings";
createNode nurbsCurve -n "Body_CTRLShape" -p "Body_CTRL";
	rename -uid "6D0B9BAC-442D-C221-A91D-D1B3E8B7D831";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 17;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		8 0 0
		7.8462822432258434 0 1.560722576129026
		7.3910362600902939 0 3.0614674589207183
		6.6517568984203619 0 4.4445618641568174
		5.6568542494923806 0 5.6568542494923806
		4.4445618641568183 0 6.6517568984203619
		3.0614674589207187 0 7.3910362600902939
		1.5607225761290267 0 7.8462822432258434
		4.8985871965894128e-16 0 8
		-1.5607225761290255 0 7.8462822432258434
		-3.0614674589207178 0 7.3910362600902939
		-4.4445618641568156 0 6.6517568984203628
		-5.6568542494923797 0 5.6568542494923806
		-6.6517568984203628 0 4.4445618641568174
		-7.3910362600902939 0 3.0614674589207191
		-7.8462822432258434 0 1.5607225761290289
		-8 0 9.7971743931788257e-16
		-7.8462822432258434 0 -1.5607225761290269
		-7.3910362600902948 0 -3.0614674589207174
		-6.6517568984203637 0 -4.4445618641568156
		-5.6568542494923815 0 -5.6568542494923797
		-4.4445618641568174 0 -6.6517568984203619
		-3.0614674589207227 0 -7.3910362600902921
		-1.5607225761290293 0 -7.8462822432258426
		-1.4695761589768238e-15 0 -8
		1.5607225761290264 0 -7.8462822432258434
		3.06146745892072 0 -7.391036260090293
		4.4445618641568148 0 -6.6517568984203637
		5.6568542494923788 0 -5.6568542494923815
		6.6517568984203619 0 -4.4445618641568174
		7.3910362600902921 0 -3.0614674589207231
		7.8462822432258426 0 -1.5607225761290298
		8 0 -1.9594348786357651e-15
		;
createNode transform -n "BodyAccessory_ZERO" -p "Body_CTRL";
	rename -uid "FF4043A6-4CED-10CF-DC17-D19608C57B17";
createNode transform -n "BodyAccessory_CTRL" -p "BodyAccessory_ZERO";
	rename -uid "8B0B7843-4E58-95F4-B75D-A7A34A9E78A4";
createNode transform -n "Back_ZERO" -p "BodyAccessory_CTRL";
	rename -uid "466B5E56-486C-703C-15DF-CEA9144F9679";
createNode transform -n "Back_CTRL" -p "Back_ZERO";
	rename -uid "E4AB1337-456B-F860-9DA1-378E91086E96";
createNode transform -n "Wings_ZERO" -p "Back_CTRL";
	rename -uid "A8410904-42FF-399E-3707-2DA485C8E550";
	setAttr ".t" -type "double3" 0 2 0 ;
createNode transform -n "Wings_CTRL" -p "Wings_ZERO";
	rename -uid "AB41AB70-49B9-843E-1717-F0B6EC84E7F3";
createNode transform -n "Opend_ZERO" -p "Wings_CTRL";
	rename -uid "6C6EAD96-4E0A-1535-1FDD-43AE74160C12";
	setAttr ".t" -type "double3" 4 1 1 ;
createNode transform -n "Opend_CTRL" -p "Opend_ZERO";
	rename -uid "6C6E3420-49C8-15AF-33C6-4DA0ABAA5405";
createNode transform -n "ROpendWing_ZERO" -p "Opend_CTRL";
	rename -uid "A4DC8883-4A28-FF10-8256-1AADA535BBE1";
createNode transform -n "ROpendWing_CTRL" -p "ROpendWing_ZERO";
	rename -uid "91C764EE-48B7-9408-C982-91B37528CA74";
createNode nurbsCurve -n "ROpendWing_CTRLShape" -p "ROpendWing_CTRL";
	rename -uid "DB6644BB-4CD7-FA11-43F8-C79E704269E7";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 0 1.8
		0 0.35116257962903086 1.7654135047258148
		0 0.68883017825716164 1.6629831585203161
		0 1.0000264194352839 1.4966453021445814
		0 1.2727922061357857 1.2727922061357857
		0 1.4966453021445814 1.0000264194352841
		0 1.6629831585203161 0.68883017825716175
		0 1.7654135047258148 0.35116257962903102
		0 1.8 1.1021821192326179e-16
		0 1.7654135047258148 -0.35116257962903075
		0 1.6629831585203161 -0.68883017825716153
		0 1.4966453021445816 -1.0000264194352835
		0 1.2727922061357857 -1.2727922061357855
		0 1.0000264194352839 -1.4966453021445816
		0 0.68883017825716186 -1.6629831585203161
		0 0.35116257962903152 -1.7654135047258148
		0 2.2043642384652358e-16 -1.8
		0 -0.35116257962903108 -1.7654135047258148
		0 -0.68883017825716142 -1.6629831585203163
		0 -1.0000264194352835 -1.4966453021445818
		0 -1.2727922061357855 -1.2727922061357859
		0 -1.4966453021445814 -1.0000264194352839
		0 -1.6629831585203159 -0.68883017825716264
		0 -1.7654135047258146 -0.35116257962903158
		0 -1.8 -3.3065463576978537e-16
		0 -1.7654135047258148 0.35116257962903097
		0 -1.6629831585203159 0.68883017825716197
		0 -1.4966453021445818 1.0000264194352833
		0 -1.2727922061357859 1.2727922061357853
		0 -1.0000264194352839 1.4966453021445814
		0 -0.68883017825716275 1.6629831585203159
		0 -0.35116257962903169 1.7654135047258146
		0 -4.4087284769304716e-16 1.8
		;
createNode transform -n "ROpendWing01_ZERO" -p "ROpendWing_CTRL";
	rename -uid "DAEEDDF7-4CFD-7A53-97DB-B8AF2089D24A";
	setAttr ".t" -type "double3" 6 0 0 ;
createNode transform -n "ROpendWing01_CTRL" -p "ROpendWing01_ZERO";
	rename -uid "A2D7AE21-45CD-2C29-EB21-ACA541FCBFB8";
createNode nurbsCurve -n "ROpendWing01_CTRLShape" -p "ROpendWing01_CTRL";
	rename -uid "D34B7D97-46B1-26A4-6FF6-3394B3B12FF7";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 0 1.8
		0 0.35116257962903086 1.7654135047258148
		0 0.68883017825716164 1.6629831585203161
		0 1.0000264194352839 1.4966453021445814
		0 1.2727922061357857 1.2727922061357857
		0 1.4966453021445814 1.0000264194352841
		0 1.6629831585203161 0.68883017825716175
		0 1.7654135047258148 0.35116257962903102
		0 1.8 1.1021821192326179e-16
		0 1.7654135047258148 -0.35116257962903075
		0 1.6629831585203161 -0.68883017825716153
		0 1.4966453021445816 -1.0000264194352835
		0 1.2727922061357857 -1.2727922061357855
		0 1.0000264194352839 -1.4966453021445816
		0 0.68883017825716186 -1.6629831585203161
		0 0.35116257962903152 -1.7654135047258148
		0 2.2043642384652358e-16 -1.8
		0 -0.35116257962903108 -1.7654135047258148
		0 -0.68883017825716142 -1.6629831585203163
		0 -1.0000264194352835 -1.4966453021445818
		0 -1.2727922061357855 -1.2727922061357859
		0 -1.4966453021445814 -1.0000264194352839
		0 -1.6629831585203159 -0.68883017825716264
		0 -1.7654135047258146 -0.35116257962903158
		0 -1.8 -3.3065463576978537e-16
		0 -1.7654135047258148 0.35116257962903097
		0 -1.6629831585203159 0.68883017825716197
		0 -1.4966453021445818 1.0000264194352833
		0 -1.2727922061357859 1.2727922061357853
		0 -1.0000264194352839 1.4966453021445814
		0 -0.68883017825716275 1.6629831585203159
		0 -0.35116257962903169 1.7654135047258146
		0 -4.4087284769304716e-16 1.8
		;
createNode transform -n "LOpendWing_ZERO" -p "Opend_CTRL";
	rename -uid "03D16E04-42B2-40DA-B944-D5A688BB627D";
	setAttr ".t" -type "double3" -8 0 0 ;
createNode transform -n "LOpendWing_CTRL" -p "LOpendWing_ZERO";
	rename -uid "416441DE-4EAA-C808-C98F-8190BF450B39";
createNode nurbsCurve -n "LOpendWing_CTRLShape" -p "LOpendWing_CTRL";
	rename -uid "21C7E812-4FB6-38D5-19E6-22BC2E460CB0";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 0 1.8
		0 0.35116257962903086 1.7654135047258148
		0 0.68883017825716164 1.6629831585203161
		0 1.0000264194352839 1.4966453021445814
		0 1.2727922061357857 1.2727922061357857
		0 1.4966453021445814 1.0000264194352841
		0 1.6629831585203161 0.68883017825716175
		0 1.7654135047258148 0.35116257962903102
		0 1.8 1.1021821192326179e-16
		0 1.7654135047258148 -0.35116257962903075
		0 1.6629831585203161 -0.68883017825716153
		0 1.4966453021445816 -1.0000264194352835
		0 1.2727922061357857 -1.2727922061357855
		0 1.0000264194352839 -1.4966453021445816
		0 0.68883017825716186 -1.6629831585203161
		0 0.35116257962903152 -1.7654135047258148
		0 2.2043642384652358e-16 -1.8
		0 -0.35116257962903108 -1.7654135047258148
		0 -0.68883017825716142 -1.6629831585203163
		0 -1.0000264194352835 -1.4966453021445818
		0 -1.2727922061357855 -1.2727922061357859
		0 -1.4966453021445814 -1.0000264194352839
		0 -1.6629831585203159 -0.68883017825716264
		0 -1.7654135047258146 -0.35116257962903158
		0 -1.8 -3.3065463576978537e-16
		0 -1.7654135047258148 0.35116257962903097
		0 -1.6629831585203159 0.68883017825716197
		0 -1.4966453021445818 1.0000264194352833
		0 -1.2727922061357859 1.2727922061357853
		0 -1.0000264194352839 1.4966453021445814
		0 -0.68883017825716275 1.6629831585203159
		0 -0.35116257962903169 1.7654135047258146
		0 -4.4087284769304716e-16 1.8
		;
createNode transform -n "LOpendWing01_ZERO" -p "LOpendWing_CTRL";
	rename -uid "E7C99318-4C3E-7F97-7D1F-DDA19A2847B5";
	setAttr ".t" -type "double3" -5 0 0 ;
createNode transform -n "LOpendWing01_CTRL" -p "LOpendWing01_ZERO";
	rename -uid "7289F068-4B36-BC48-946D-0A9033C62CF4";
createNode nurbsCurve -n "LOpendWing01_CTRLShape" -p "LOpendWing01_CTRL";
	rename -uid "490FB922-4289-65C6-4C52-928994AA0455";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 0 1.8
		0 0.35116257962903086 1.7654135047258148
		0 0.68883017825716164 1.6629831585203161
		0 1.0000264194352839 1.4966453021445814
		0 1.2727922061357857 1.2727922061357857
		0 1.4966453021445814 1.0000264194352841
		0 1.6629831585203161 0.68883017825716175
		0 1.7654135047258148 0.35116257962903102
		0 1.8 1.1021821192326179e-16
		0 1.7654135047258148 -0.35116257962903075
		0 1.6629831585203161 -0.68883017825716153
		0 1.4966453021445816 -1.0000264194352835
		0 1.2727922061357857 -1.2727922061357855
		0 1.0000264194352839 -1.4966453021445816
		0 0.68883017825716186 -1.6629831585203161
		0 0.35116257962903152 -1.7654135047258148
		0 2.2043642384652358e-16 -1.8
		0 -0.35116257962903108 -1.7654135047258148
		0 -0.68883017825716142 -1.6629831585203163
		0 -1.0000264194352835 -1.4966453021445818
		0 -1.2727922061357855 -1.2727922061357859
		0 -1.4966453021445814 -1.0000264194352839
		0 -1.6629831585203159 -0.68883017825716264
		0 -1.7654135047258146 -0.35116257962903158
		0 -1.8 -3.3065463576978537e-16
		0 -1.7654135047258148 0.35116257962903097
		0 -1.6629831585203159 0.68883017825716197
		0 -1.4966453021445818 1.0000264194352833
		0 -1.2727922061357859 1.2727922061357853
		0 -1.0000264194352839 1.4966453021445814
		0 -0.68883017825716275 1.6629831585203159
		0 -0.35116257962903169 1.7654135047258146
		0 -4.4087284769304716e-16 1.8
		;
createNode transform -n "Closed_ZERO" -p "Wings_CTRL";
	rename -uid "CD62A650-44BA-9DE5-9E3D-FFB49D8AA75D";
createNode transform -n "Closed_CTRL" -p "Closed_ZERO";
	rename -uid "64FF6B85-4F79-3562-214D-A2A003C4B6F4";
createNode transform -n "LClosedWing_ZERO" -p "Closed_CTRL";
	rename -uid "75B8E145-4196-164A-0831-A99EB1C4ABB2";
createNode transform -n "LClosedWing_CTRL" -p "LClosedWing_ZERO";
	rename -uid "4E7BDEC0-4390-48F2-B909-B5825522747D";
createNode nurbsCurve -n "LClosedWing_CTRLShape" -p "LClosedWing_CTRL";
	rename -uid "C874C3AA-4DD0-C8AC-726C-8590BD9A627A";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 0 1.8
		0 0.35116257962903086 1.7654135047258148
		0 0.68883017825716164 1.6629831585203161
		0 1.0000264194352839 1.4966453021445814
		0 1.2727922061357857 1.2727922061357857
		0 1.4966453021445814 1.0000264194352841
		0 1.6629831585203161 0.68883017825716175
		0 1.7654135047258148 0.35116257962903102
		0 1.8 1.1021821192326179e-16
		0 1.7654135047258148 -0.35116257962903075
		0 1.6629831585203161 -0.68883017825716153
		0 1.4966453021445816 -1.0000264194352835
		0 1.2727922061357857 -1.2727922061357855
		0 1.0000264194352839 -1.4966453021445816
		0 0.68883017825716186 -1.6629831585203161
		0 0.35116257962903152 -1.7654135047258148
		0 2.2043642384652358e-16 -1.8
		0 -0.35116257962903108 -1.7654135047258148
		0 -0.68883017825716142 -1.6629831585203163
		0 -1.0000264194352835 -1.4966453021445818
		0 -1.2727922061357855 -1.2727922061357859
		0 -1.4966453021445814 -1.0000264194352839
		0 -1.6629831585203159 -0.68883017825716264
		0 -1.7654135047258146 -0.35116257962903158
		0 -1.8 -3.3065463576978537e-16
		0 -1.7654135047258148 0.35116257962903097
		0 -1.6629831585203159 0.68883017825716197
		0 -1.4966453021445818 1.0000264194352833
		0 -1.2727922061357859 1.2727922061357853
		0 -1.0000264194352839 1.4966453021445814
		0 -0.68883017825716275 1.6629831585203159
		0 -0.35116257962903169 1.7654135047258146
		0 -4.4087284769304716e-16 1.8
		;
createNode transform -n "RClosedWing_ZERO" -p "Closed_CTRL";
	rename -uid "874660E7-41A9-94C0-EE46-80BC14DF8144";
createNode transform -n "RClosedWing_CTRL" -p "RClosedWing_ZERO";
	rename -uid "8EFE5236-42FA-F95E-2381-19A49A4ECE12";
createNode nurbsCurve -n "RClosedWing_CTRLShape" -p "RClosedWing_CTRL";
	rename -uid "58CAFD3F-440D-6832-FE62-75A3138E4B26";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 0 1.8
		0 0.35116257962903086 1.7654135047258148
		0 0.68883017825716164 1.6629831585203161
		0 1.0000264194352839 1.4966453021445814
		0 1.2727922061357857 1.2727922061357857
		0 1.4966453021445814 1.0000264194352841
		0 1.6629831585203161 0.68883017825716175
		0 1.7654135047258148 0.35116257962903102
		0 1.8 1.1021821192326179e-16
		0 1.7654135047258148 -0.35116257962903075
		0 1.6629831585203161 -0.68883017825716153
		0 1.4966453021445816 -1.0000264194352835
		0 1.2727922061357857 -1.2727922061357855
		0 1.0000264194352839 -1.4966453021445816
		0 0.68883017825716186 -1.6629831585203161
		0 0.35116257962903152 -1.7654135047258148
		0 2.2043642384652358e-16 -1.8
		0 -0.35116257962903108 -1.7654135047258148
		0 -0.68883017825716142 -1.6629831585203163
		0 -1.0000264194352835 -1.4966453021445818
		0 -1.2727922061357855 -1.2727922061357859
		0 -1.4966453021445814 -1.0000264194352839
		0 -1.6629831585203159 -0.68883017825716264
		0 -1.7654135047258146 -0.35116257962903158
		0 -1.8 -3.3065463576978537e-16
		0 -1.7654135047258148 0.35116257962903097
		0 -1.6629831585203159 0.68883017825716197
		0 -1.4966453021445818 1.0000264194352833
		0 -1.2727922061357859 1.2727922061357853
		0 -1.0000264194352839 1.4966453021445814
		0 -0.68883017825716275 1.6629831585203159
		0 -0.35116257962903169 1.7654135047258146
		0 -4.4087284769304716e-16 1.8
		;
createNode transform -n "Butt_ZERO" -p "BodyAccessory_CTRL";
	rename -uid "3272AB6D-429E-659A-8DE2-9B855791C08C";
	setAttr ".t" -type "double3" 0 -14 8 ;
createNode transform -n "Butt_CTRL" -p "Butt_ZERO";
	rename -uid "C1511567-429F-0E81-8320-5BA0AC50791C";
createNode transform -n "Tail_ZERO" -p "Butt_CTRL";
	rename -uid "D23B83B0-4497-350C-BFCE-A0B4442EE31C";
	setAttr ".t" -type "double3" 0 16 0 ;
createNode transform -n "Tail_CTRL" -p "Tail_ZERO";
	rename -uid "0035AB19-4852-030A-04C8-FBA6E2865AF3";
createNode nurbsCurve -n "Tail_CTRLShape" -p "Tail_CTRL";
	rename -uid "D64D7AC4-4C97-65D8-1E5D-8A8EF1116A71";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 9;
	setAttr ".cc" -type "nurbsCurve"
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		4.4000000000000004 -1 7
		4.3154552337742142 -1 7.8583974168709645
		4.0650699430496617 -1 8.6838071024063943
		3.6584662941311992 -1 9.4445090252862496
		3.1112698372208096 -1 10.11126983722081
		2.4445090252862505 -1 10.658466294131198
		1.6838071024063954 -1 11.065069943049661
		0.85839741687096471 -1 11.315455233774214
		2.6942229581241775e-16 -1 11.4
		-0.85839741687096416 -1 11.315455233774214
		-1.683807102406395 -1 11.065069943049661
		-2.4445090252862487 -1 10.6584662941312
		-3.1112698372208092 -1 10.11126983722081
		-3.6584662941311996 -1 9.4445090252862496
		-4.0650699430496617 -1 8.6838071024063961
		-4.3154552337742142 -1 7.8583974168709663
		-4.4000000000000004 -1 7.0000000000000009
		-4.3154552337742142 -1 6.1416025831290355
		-4.0650699430496626 -1 5.3161928975936057
		-3.6584662941312005 -1 4.5554909747137513
		-3.1112698372208101 -1 3.8887301627791908
		-2.4445090252862496 -1 3.3415337058688008
		-1.6838071024063976 -1 2.9349300569503392
		-0.85839741687096616 -1 2.6845447662257866
		-8.082668874372531e-16 -1 2.5999999999999996
		0.8583974168709646 -1 2.6845447662257858
		1.6838071024063961 -1 2.9349300569503383
		2.4445090252862482 -1 3.3415337058687995
		3.1112698372208087 -1 3.8887301627791899
		3.6584662941311992 -1 4.5554909747137504
		4.0650699430496608 -1 5.3161928975936021
		4.3154552337742134 -1 6.1416025831290337
		4.4000000000000004 -1 6.9999999999999991
		;
createNode transform -n "BodyParts_ZERO" -p "Body_CTRL";
	rename -uid "13AA0CA7-43C0-F260-DD17-FF814E914262";
createNode transform -n "BodyParts_CTRL" -p "BodyParts_ZERO";
	rename -uid "776B7058-46CE-8501-73B2-E5BDE4C0964C";
createNode transform -n "Legs_ZERO" -p "BodyParts_CTRL";
	rename -uid "DC684C2F-4ACC-18D4-95E9-CDAD91EA9530";
	setAttr ".t" -type "double3" 0 -14 0 ;
createNode transform -n "Legs_CTRL" -p "Legs_ZERO";
	rename -uid "DF266792-4ECC-FF8A-65FC-83AF58F23BC2";
createNode transform -n "Shoulders_ZERO" -p "Legs_CTRL";
	rename -uid "20643FDE-44C1-ED11-BF66-9C81FFCA6474";
	setAttr ".t" -type "double3" 0 13 -4 ;
createNode transform -n "Shoulders_CTRL" -p "Shoulders_ZERO";
	rename -uid "7EC5E3A1-48ED-4DF4-37FD-5BA0AF98392D";
	setAttr -l on -k off ".sx";
	setAttr -l on -k off ".sy";
	setAttr -l on -k off ".sz";
createNode nurbsCurve -n "Shoulders_CTRLShape" -p "Shoulders_CTRL";
	rename -uid "315AFAB2-43F7-D689-D7F3-6BA8C0CC7954";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 18;
	setAttr ".cc" -type "nurbsCurve"
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		6.0499999999999998 0 0
		5.9337509464395444 1.180296448197576 0
		5.589471171693285 2.3152347658087931 0
		5.030391154430399 3.361199909768593 0
		4.277996026178613 4.277996026178613 0
		3.3611999097685938 5.030391154430399 0
		2.3152347658087935 5.589471171693285 0
		1.1802964481975764 5.9337509464395444 0
		3.7045565674207433e-16 6.0499999999999998 0
		-1.1802964481975755 5.9337509464395444 0
		-2.3152347658087926 5.589471171693285 0
		-3.3611999097685916 5.030391154430399 0
		-4.2779960261786121 4.277996026178613 0
		-5.030391154430399 3.361199909768593 0
		-5.589471171693285 2.3152347658087939 0
		-5.9337509464395444 1.180296448197578 0
		-6.0499999999999998 7.4091131348414865e-16 0
		-5.9337509464395444 -1.1802964481975766 0
		-5.589471171693285 -2.3152347658087926 0
		-5.0303911544303999 -3.3611999097685916 0
		-4.277996026178613 -4.2779960261786121 0
		-3.361199909768593 -5.030391154430399 0
		-2.3152347658087966 -5.5894711716932832 0
		-1.1802964481975784 -5.9337509464395435 0
		-1.1113669702262229e-15 -6.0499999999999998 0
		1.1802964481975762 -5.9337509464395444 0
		2.3152347658087944 -5.5894711716932841 0
		3.3611999097685912 -5.0303911544303999 0
		4.2779960261786112 -4.277996026178613 0
		5.030391154430399 -3.361199909768593 0
		5.5894711716932832 -2.3152347658087966 0
		5.9337509464395435 -1.1802964481975786 0
		6.0499999999999998 -1.4818226269682973e-15 0
		;
createNode transform -n "ForeLegs_ZERO" -p "Shoulders_CTRL";
	rename -uid "D4B60794-46AD-2D43-EA9A-948BFDB3D467";
	setAttr ".t" -type "double3" 0 -13 4 ;
createNode transform -n "ForeLegs_CTRL" -p "ForeLegs_ZERO";
	rename -uid "DF0F94CC-46D4-DE4B-8D6C-39952BFEF92E";
createNode transform -n "LForeLeg_ZERO" -p "ForeLegs_CTRL";
	rename -uid "53B9071D-41B8-C3B4-86BD-A795548A8314";
	setAttr ".t" -type "double3" -3 13 -4 ;
createNode transform -n "LForeLeg_CTRL" -p "LForeLeg_ZERO";
	rename -uid "711586F1-45C0-C7AE-0EAF-0C971BD7455E";
createNode nurbsCurve -n "LForeLeg_CTRLShape" -p "LForeLeg_CTRL";
	rename -uid "310EFD25-4AB8-DF0B-D8D3-6BA72C50C0AA";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 -0.69999999999999996 1.5
		0 -0.40736451697580756 1.4711779206048456
		0 -0.12597485145236531 1.38581929876693
		0 0.13335534952940331 1.2472044184538178
		0 0.36066017177982146 1.0606601717798214
		0 0.54720441845381784 0.83335534952940349
		0 0.68581929876693004 0.57402514854763476
		0 0.77117792060484569 0.29263548302419251
		0 0.80000000000000004 9.1848509936051484e-17
		0 0.77117792060484569 -0.29263548302419229
		0 0.68581929876693004 -0.57402514854763464
		0 0.54720441845381806 -0.83335534952940293
		0 0.36066017177982146 -1.0606601717798212
		0 0.13335534952940331 -1.247204418453818
		0 -0.12597485145236509 -1.38581929876693
		0 -0.40736451697580706 -1.4711779206048456
		0 -0.69999999999999973 -1.5
		0 -0.99263548302419247 -1.4711779206048456
		0 -1.2740251485476346 -1.3858192987669302
		0 -1.533355349529403 -1.2472044184538182
		0 -1.7606601717798211 -1.0606601717798214
		0 -1.9472044184538178 -0.83335534952940327
		0 -2.0858192987669297 -0.57402514854763553
		0 -2.1711779206048454 -0.29263548302419301
		0 -2.2000000000000002 -2.7554552980815448e-16
		0 -2.1711779206048458 0.29263548302419246
		0 -2.0858192987669302 0.57402514854763498
		0 -1.9472044184538182 0.83335534952940282
		0 -1.7606601717798214 1.060660171779821
		0 -1.5333553495294032 1.2472044184538178
		0 -1.2740251485476355 1.3858192987669298
		0 -0.99263548302419302 1.4711779206048454
		0 -0.70000000000000029 1.5
		;
createNode transform -n "LFrontCalf_ZERO" -p "LForeLeg_CTRL";
	rename -uid "A5798DC9-441D-58CB-767D-F9879A716DDF";
	setAttr ".t" -type "double3" 0.5 -5 0 ;
createNode transform -n "LFrontCalf_CTRL" -p "LFrontCalf_ZERO";
	rename -uid "30895FFB-47B1-C38A-4DBC-F2952AD9751D";
createNode nurbsCurve -n "LFrontCalf_CTRLShape" -p "LFrontCalf_CTRL";
	rename -uid "F3AE04A5-4062-A03F-4BF1-E8B3AAC15A47";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 -0.69999999999999996 1.5
		0 -0.40736451697580756 1.4711779206048456
		0 -0.12597485145236531 1.38581929876693
		0 0.13335534952940331 1.2472044184538178
		0 0.36066017177982146 1.0606601717798214
		0 0.54720441845381784 0.83335534952940349
		0 0.68581929876693004 0.57402514854763476
		0 0.77117792060484569 0.29263548302419251
		0 0.80000000000000004 9.1848509936051484e-17
		0 0.77117792060484569 -0.29263548302419229
		0 0.68581929876693004 -0.57402514854763464
		0 0.54720441845381806 -0.83335534952940293
		0 0.36066017177982146 -1.0606601717798212
		0 0.13335534952940331 -1.247204418453818
		0 -0.12597485145236509 -1.38581929876693
		0 -0.40736451697580706 -1.4711779206048456
		0 -0.69999999999999973 -1.5
		0 -0.99263548302419247 -1.4711779206048456
		0 -1.2740251485476346 -1.3858192987669302
		0 -1.533355349529403 -1.2472044184538182
		0 -1.7606601717798211 -1.0606601717798214
		0 -1.9472044184538178 -0.83335534952940327
		0 -2.0858192987669297 -0.57402514854763553
		0 -2.1711779206048454 -0.29263548302419301
		0 -2.2000000000000002 -2.7554552980815448e-16
		0 -2.1711779206048458 0.29263548302419246
		0 -2.0858192987669302 0.57402514854763498
		0 -1.9472044184538182 0.83335534952940282
		0 -1.7606601717798214 1.060660171779821
		0 -1.5333553495294032 1.2472044184538178
		0 -1.2740251485476355 1.3858192987669298
		0 -0.99263548302419302 1.4711779206048454
		0 -0.70000000000000029 1.5
		;
createNode transform -n "LFrontHoof_ZERO" -p "LFrontCalf_CTRL";
	rename -uid "A959DF5C-4D7C-130E-9352-0382CC24153E";
	setAttr ".t" -type "double3" 0 -5 -1.5 ;
createNode transform -n "LFrontHoof_CTRL" -p "LFrontHoof_ZERO";
	rename -uid "544FCAB8-439A-7486-A763-D6A051C272B2";
createNode nurbsCurve -n "LFrontHoof_CTRLShape" -p "LFrontHoof_CTRL";
	rename -uid "DDA9A232-4E9F-6145-1C56-2AA9518085F4";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 -0.69999999999999996 1.5
		0 -0.40736451697580756 1.4711779206048456
		0 -0.12597485145236531 1.38581929876693
		0 0.13335534952940331 1.2472044184538178
		0 0.36066017177982146 1.0606601717798214
		0 0.54720441845381784 0.83335534952940349
		0 0.68581929876693004 0.57402514854763476
		0 0.77117792060484569 0.29263548302419251
		0 0.80000000000000004 9.1848509936051484e-17
		0 0.77117792060484569 -0.29263548302419229
		0 0.68581929876693004 -0.57402514854763464
		0 0.54720441845381806 -0.83335534952940293
		0 0.36066017177982146 -1.0606601717798212
		0 0.13335534952940331 -1.247204418453818
		0 -0.12597485145236509 -1.38581929876693
		0 -0.40736451697580706 -1.4711779206048456
		0 -0.69999999999999973 -1.5
		0 -0.99263548302419247 -1.4711779206048456
		0 -1.2740251485476346 -1.3858192987669302
		0 -1.533355349529403 -1.2472044184538182
		0 -1.7606601717798211 -1.0606601717798214
		0 -1.9472044184538178 -0.83335534952940327
		0 -2.0858192987669297 -0.57402514854763553
		0 -2.1711779206048454 -0.29263548302419301
		0 -2.2000000000000002 -2.7554552980815448e-16
		0 -2.1711779206048458 0.29263548302419246
		0 -2.0858192987669302 0.57402514854763498
		0 -1.9472044184538182 0.83335534952940282
		0 -1.7606601717798214 1.060660171779821
		0 -1.5333553495294032 1.2472044184538178
		0 -1.2740251485476355 1.3858192987669298
		0 -0.99263548302419302 1.4711779206048454
		0 -0.70000000000000029 1.5
		;
createNode transform -n "LFrontHoofLocator_ZERO" -p "LFrontHoof_CTRL";
	rename -uid "0BCB5158-4AB6-5377-8B4E-C8A717C9E609";
	setAttr ".t" -type "double3" 0 0 3 ;
createNode transform -n "LFrontHoofLocator_CTRL" -p "LFrontHoofLocator_ZERO";
	rename -uid "C7B9E90E-42A3-6ED5-A5FB-09A244F7C657";
createNode transform -n "RForeLeg_ZERO" -p "ForeLegs_CTRL";
	rename -uid "736F40AD-49AB-89C0-4BA6-BE824C5A45DC";
	setAttr ".t" -type "double3" 3 13 -4 ;
createNode transform -n "RForeLeg_CTRL" -p "RForeLeg_ZERO";
	rename -uid "1CBB0FCD-4172-907D-21E7-1286FC47370D";
createNode nurbsCurve -n "RForeLeg_CTRLShape" -p "RForeLeg_CTRL";
	rename -uid "DA8646D4-460C-3CF1-472A-F6B15409AD10";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 -0.69999999999999996 1.5
		0 -0.40736451697580756 1.4711779206048456
		0 -0.12597485145236531 1.38581929876693
		0 0.13335534952940331 1.2472044184538178
		0 0.36066017177982146 1.0606601717798214
		0 0.54720441845381784 0.83335534952940349
		0 0.68581929876693004 0.57402514854763476
		0 0.77117792060484569 0.29263548302419251
		0 0.80000000000000004 9.1848509936051484e-17
		0 0.77117792060484569 -0.29263548302419229
		0 0.68581929876693004 -0.57402514854763464
		0 0.54720441845381806 -0.83335534952940293
		0 0.36066017177982146 -1.0606601717798212
		0 0.13335534952940331 -1.247204418453818
		0 -0.12597485145236509 -1.38581929876693
		0 -0.40736451697580706 -1.4711779206048456
		0 -0.69999999999999973 -1.5
		0 -0.99263548302419247 -1.4711779206048456
		0 -1.2740251485476346 -1.3858192987669302
		0 -1.533355349529403 -1.2472044184538182
		0 -1.7606601717798211 -1.0606601717798214
		0 -1.9472044184538178 -0.83335534952940327
		0 -2.0858192987669297 -0.57402514854763553
		0 -2.1711779206048454 -0.29263548302419301
		0 -2.2000000000000002 -2.7554552980815448e-16
		0 -2.1711779206048458 0.29263548302419246
		0 -2.0858192987669302 0.57402514854763498
		0 -1.9472044184538182 0.83335534952940282
		0 -1.7606601717798214 1.060660171779821
		0 -1.5333553495294032 1.2472044184538178
		0 -1.2740251485476355 1.3858192987669298
		0 -0.99263548302419302 1.4711779206048454
		0 -0.70000000000000029 1.5
		;
createNode transform -n "RFrontCalf_ZERO" -p "RForeLeg_CTRL";
	rename -uid "AA58E4CC-4727-5C9B-0415-7AADA99AD938";
	setAttr ".t" -type "double3" -0.5 -5 0 ;
createNode transform -n "RFrontCalf_CTRL" -p "RFrontCalf_ZERO";
	rename -uid "A9B76B2C-486F-1C3A-8592-C5B043D782D9";
createNode nurbsCurve -n "RFrontCalf_CTRLShape" -p "RFrontCalf_CTRL";
	rename -uid "5CD77BBB-4072-0D91-2E57-CF97F80A7079";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 -0.69999999999999996 1.5
		0 -0.40736451697580756 1.4711779206048456
		0 -0.12597485145236531 1.38581929876693
		0 0.13335534952940331 1.2472044184538178
		0 0.36066017177982146 1.0606601717798214
		0 0.54720441845381784 0.83335534952940349
		0 0.68581929876693004 0.57402514854763476
		0 0.77117792060484569 0.29263548302419251
		0 0.80000000000000004 9.1848509936051484e-17
		0 0.77117792060484569 -0.29263548302419229
		0 0.68581929876693004 -0.57402514854763464
		0 0.54720441845381806 -0.83335534952940293
		0 0.36066017177982146 -1.0606601717798212
		0 0.13335534952940331 -1.247204418453818
		0 -0.12597485145236509 -1.38581929876693
		0 -0.40736451697580706 -1.4711779206048456
		0 -0.69999999999999973 -1.5
		0 -0.99263548302419247 -1.4711779206048456
		0 -1.2740251485476346 -1.3858192987669302
		0 -1.533355349529403 -1.2472044184538182
		0 -1.7606601717798211 -1.0606601717798214
		0 -1.9472044184538178 -0.83335534952940327
		0 -2.0858192987669297 -0.57402514854763553
		0 -2.1711779206048454 -0.29263548302419301
		0 -2.2000000000000002 -2.7554552980815448e-16
		0 -2.1711779206048458 0.29263548302419246
		0 -2.0858192987669302 0.57402514854763498
		0 -1.9472044184538182 0.83335534952940282
		0 -1.7606601717798214 1.060660171779821
		0 -1.5333553495294032 1.2472044184538178
		0 -1.2740251485476355 1.3858192987669298
		0 -0.99263548302419302 1.4711779206048454
		0 -0.70000000000000029 1.5
		;
createNode transform -n "RFrontHoof_ZERO" -p "RFrontCalf_CTRL";
	rename -uid "9D8A12C5-4527-4166-1810-BEBE64C0E539";
	setAttr ".t" -type "double3" 0 -5 -1.5 ;
createNode transform -n "RFrontHoof_CTRL" -p "RFrontHoof_ZERO";
	rename -uid "692582A9-4528-AC84-175B-83AFF1F3DAA9";
createNode nurbsCurve -n "RFrontHoof_CTRLShape" -p "RFrontHoof_CTRL";
	rename -uid "50782569-482F-AE23-4EB0-12B33CE81C72";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 -0.69999999999999996 1.5
		0 -0.40736451697580756 1.4711779206048456
		0 -0.12597485145236531 1.38581929876693
		0 0.13335534952940331 1.2472044184538178
		0 0.36066017177982146 1.0606601717798214
		0 0.54720441845381784 0.83335534952940349
		0 0.68581929876693004 0.57402514854763476
		0 0.77117792060484569 0.29263548302419251
		0 0.80000000000000004 9.1848509936051484e-17
		0 0.77117792060484569 -0.29263548302419229
		0 0.68581929876693004 -0.57402514854763464
		0 0.54720441845381806 -0.83335534952940293
		0 0.36066017177982146 -1.0606601717798212
		0 0.13335534952940331 -1.247204418453818
		0 -0.12597485145236509 -1.38581929876693
		0 -0.40736451697580706 -1.4711779206048456
		0 -0.69999999999999973 -1.5
		0 -0.99263548302419247 -1.4711779206048456
		0 -1.2740251485476346 -1.3858192987669302
		0 -1.533355349529403 -1.2472044184538182
		0 -1.7606601717798211 -1.0606601717798214
		0 -1.9472044184538178 -0.83335534952940327
		0 -2.0858192987669297 -0.57402514854763553
		0 -2.1711779206048454 -0.29263548302419301
		0 -2.2000000000000002 -2.7554552980815448e-16
		0 -2.1711779206048458 0.29263548302419246
		0 -2.0858192987669302 0.57402514854763498
		0 -1.9472044184538182 0.83335534952940282
		0 -1.7606601717798214 1.060660171779821
		0 -1.5333553495294032 1.2472044184538178
		0 -1.2740251485476355 1.3858192987669298
		0 -0.99263548302419302 1.4711779206048454
		0 -0.70000000000000029 1.5
		;
createNode transform -n "RFrontHoofLocator_ZERO" -p "RFrontHoof_CTRL";
	rename -uid "32DFCF4C-4597-7C84-9346-91AC443190C9";
	setAttr ".t" -type "double3" -0.020950000000000024 0.035250000000000004 2.82221 ;
createNode transform -n "RFrontHoofLocator_CTRL" -p "RFrontHoofLocator_ZERO";
	rename -uid "47D98B50-4244-152D-E8A4-A6AB36D2F81E";
createNode joint -n "LForeLeg_IKJ" -p "ForeLegs_CTRL";
	rename -uid "7A585222-4D15-90C6-B53D-05874E3272DB";
	setAttr ".t" -type "double3" -3 13 -4 ;
	setAttr ".ssc" no;
	setAttr ".ds" 2;
createNode joint -n "LFrontCalf_IKJ" -p "LForeLeg_IKJ";
	rename -uid "8A6778DA-4B5C-BC1B-B04F-E8B80F4F4AD4";
	setAttr ".t" -type "double3" 0.5 -5 0 ;
	setAttr ".ssc" no;
	setAttr ".ds" 2;
createNode joint -n "LFrontHoof_IKJ" -p "LFrontCalf_IKJ";
	rename -uid "60E4156E-486B-C6F3-A4A8-C698CB63F86A";
	setAttr ".t" -type "double3" 0 -5 -1.5 ;
	setAttr ".ssc" no;
	setAttr ".ds" 2;
createNode orientConstraint -n "LFrontHoof_IKJ_orientConstraint1" -p "LFrontHoof_IKJ";
	rename -uid "A38C1381-44AF-7ED4-A037-8299A3BF3A66";
	addAttr -dcb 0 -ci true -k true -sn "w0" -ln "LFrontIK_CTRLW0" -dv 1 -min 0 -at "double";
	setAttr -k on ".nds";
	setAttr -k off ".v";
	setAttr -k off ".tx";
	setAttr -k off ".ty";
	setAttr -k off ".tz";
	setAttr -k off ".rx";
	setAttr -k off ".ry";
	setAttr -k off ".rz";
	setAttr -k off ".sx";
	setAttr -k off ".sy";
	setAttr -k off ".sz";
	setAttr ".erp" yes;
	setAttr -k on ".w0";
createNode ikEffector -n "effector1" -p "LFrontCalf_IKJ";
	rename -uid "CDF6DAD7-44E8-E960-1392-049F9967D2E4";
	setAttr ".v" no;
	setAttr ".hd" yes;
createNode joint -n "RForeLeg_IKJ" -p "ForeLegs_CTRL";
	rename -uid "A40CBA39-44C6-86DE-A039-27A81575CF1C";
	setAttr ".t" -type "double3" 3 13 -4 ;
	setAttr ".r" -type "double3" 6.93061144524928e-16 1.3861222890498555e-14 2.0791834335747833e-15 ;
	setAttr ".ssc" no;
	setAttr ".ds" 2;
createNode joint -n "RFrontCalf_IKJ" -p "RForeLeg_IKJ";
	rename -uid "3B5B98A6-4FE0-C236-689B-DB924AE58855";
	setAttr ".t" -type "double3" -0.5 -5 0 ;
	setAttr ".ssc" no;
	setAttr ".ds" 2;
createNode joint -n "RFrontHoof_IKJ" -p "RFrontCalf_IKJ";
	rename -uid "510B4D0D-40F1-6DF4-148B-8CAA8E9035E5";
	setAttr ".t" -type "double3" 0 -5 -1.5 ;
	setAttr ".ssc" no;
	setAttr ".ds" 2;
createNode orientConstraint -n "RFrontHoof_IKJ_orientConstraint1" -p "RFrontHoof_IKJ";
	rename -uid "71550147-4499-62A0-0EA4-079964BB02B4";
	addAttr -dcb 0 -ci true -k true -sn "w0" -ln "RFrontIK_CTRLW0" -dv 1 -min 0 -at "double";
	setAttr -k on ".nds";
	setAttr -k off ".v";
	setAttr -k off ".tx";
	setAttr -k off ".ty";
	setAttr -k off ".tz";
	setAttr -k off ".rx";
	setAttr -k off ".ry";
	setAttr -k off ".rz";
	setAttr -k off ".sx";
	setAttr -k off ".sy";
	setAttr -k off ".sz";
	setAttr ".erp" yes;
	setAttr -k on ".w0";
createNode ikEffector -n "effector3" -p "RFrontCalf_IKJ";
	rename -uid "2AC4C2B0-4245-779B-663C-8E88B2804503";
	setAttr ".v" no;
	setAttr ".hd" yes;
createNode transform -n "Hips_ZERO" -p "Legs_CTRL";
	rename -uid "FC59F2AA-4BAF-BD9C-6402-D29A3B59EEB3";
	setAttr ".t" -type "double3" 0 13 5.75 ;
createNode transform -n "Hips_CTRL" -p "Hips_ZERO";
	rename -uid "57F1FCDD-4095-E393-E02B-0BAD97A1AE53";
	setAttr -l on -k off ".sx";
	setAttr -l on -k off ".sy";
	setAttr -l on -k off ".sz";
createNode nurbsCurve -n "Hips_CTRLShape" -p "Hips_CTRL";
	rename -uid "7932F695-4B3D-8ED3-BE83-F1AF0666C7FA";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 18;
	setAttr ".cc" -type "nurbsCurve"
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		6.0499999999999998 0 0
		5.9337509464395444 1.180296448197576 0
		5.589471171693285 2.3152347658087931 0
		5.030391154430399 3.361199909768593 0
		4.277996026178613 4.277996026178613 0
		3.3611999097685938 5.030391154430399 0
		2.3152347658087935 5.589471171693285 0
		1.1802964481975764 5.9337509464395444 0
		3.7045565674207433e-16 6.0499999999999998 0
		-1.1802964481975755 5.9337509464395444 0
		-2.3152347658087926 5.589471171693285 0
		-3.3611999097685916 5.030391154430399 0
		-4.2779960261786121 4.277996026178613 0
		-5.030391154430399 3.361199909768593 0
		-5.589471171693285 2.3152347658087939 0
		-5.9337509464395444 1.180296448197578 0
		-6.0499999999999998 7.4091131348414865e-16 0
		-5.9337509464395444 -1.1802964481975766 0
		-5.589471171693285 -2.3152347658087926 0
		-5.0303911544303999 -3.3611999097685916 0
		-4.277996026178613 -4.2779960261786121 0
		-3.361199909768593 -5.030391154430399 0
		-2.3152347658087966 -5.5894711716932832 0
		-1.1802964481975784 -5.9337509464395435 0
		-1.1113669702262229e-15 -6.0499999999999998 0
		1.1802964481975762 -5.9337509464395444 0
		2.3152347658087944 -5.5894711716932841 0
		3.3611999097685912 -5.0303911544303999 0
		4.2779960261786112 -4.277996026178613 0
		5.030391154430399 -3.361199909768593 0
		5.5894711716932832 -2.3152347658087966 0
		5.9337509464395435 -1.1802964481975786 0
		6.0499999999999998 -1.4818226269682973e-15 0
		;
createNode transform -n "HindLegs_ZERO" -p "Hips_CTRL";
	rename -uid "16A00C4C-486A-0A61-85B6-9288141E361D";
	setAttr ".t" -type "double3" 0 -13 -5.75 ;
createNode transform -n "HindLegs_CTRL" -p "HindLegs_ZERO";
	rename -uid "9202C84E-4D6F-EE83-3D49-8392F41FFEC4";
createNode transform -n "RHindLeg_ZERO" -p "HindLegs_CTRL";
	rename -uid "2F93DB7D-4840-6098-6E6D-20805CD8D019";
	setAttr ".t" -type "double3" 3 13 5.5 ;
createNode transform -n "RHindLeg_CTRL" -p "RHindLeg_ZERO";
	rename -uid "B04534B6-4A1B-67FD-C3EF-8A9553763C71";
createNode nurbsCurve -n "RHindLeg_CTRLShape" -p "RHindLeg_CTRL";
	rename -uid "BABE9D7E-46BF-699A-7DB3-F48D39D18B09";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 -0.69999999999999996 1.5
		0 -0.40736451697580756 1.4711779206048456
		0 -0.12597485145236531 1.38581929876693
		0 0.13335534952940331 1.2472044184538178
		0 0.36066017177982146 1.0606601717798214
		0 0.54720441845381784 0.83335534952940349
		0 0.68581929876693004 0.57402514854763476
		0 0.77117792060484569 0.29263548302419251
		0 0.80000000000000004 9.1848509936051484e-17
		0 0.77117792060484569 -0.29263548302419229
		0 0.68581929876693004 -0.57402514854763464
		0 0.54720441845381806 -0.83335534952940293
		0 0.36066017177982146 -1.0606601717798212
		0 0.13335534952940331 -1.247204418453818
		0 -0.12597485145236509 -1.38581929876693
		0 -0.40736451697580706 -1.4711779206048456
		0 -0.69999999999999973 -1.5
		0 -0.99263548302419247 -1.4711779206048456
		0 -1.2740251485476346 -1.3858192987669302
		0 -1.533355349529403 -1.2472044184538182
		0 -1.7606601717798211 -1.0606601717798214
		0 -1.9472044184538178 -0.83335534952940327
		0 -2.0858192987669297 -0.57402514854763553
		0 -2.1711779206048454 -0.29263548302419301
		0 -2.2000000000000002 -2.7554552980815448e-16
		0 -2.1711779206048458 0.29263548302419246
		0 -2.0858192987669302 0.57402514854763498
		0 -1.9472044184538182 0.83335534952940282
		0 -1.7606601717798214 1.060660171779821
		0 -1.5333553495294032 1.2472044184538178
		0 -1.2740251485476355 1.3858192987669298
		0 -0.99263548302419302 1.4711779206048454
		0 -0.70000000000000029 1.5
		;
createNode transform -n "RHindCalf_ZERO" -p "RHindLeg_CTRL";
	rename -uid "9FCA30CE-4B0A-DC87-792B-28BBBCB1DE7D";
	setAttr ".t" -type "double3" 0 -3 1.5 ;
createNode transform -n "RHindCalf_CTRL" -p "RHindCalf_ZERO";
	rename -uid "9C6E38FB-4AF8-4842-F933-428A78FFC790";
createNode nurbsCurve -n "RHindCalf_CTRLShape" -p "RHindCalf_CTRL";
	rename -uid "D8923738-4ABC-6155-D00A-8783B6CB8B37";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 -0.69999999999999996 1.5
		0 -0.40736451697580756 1.4711779206048456
		0 -0.12597485145236531 1.38581929876693
		0 0.13335534952940331 1.2472044184538178
		0 0.36066017177982146 1.0606601717798214
		0 0.54720441845381784 0.83335534952940349
		0 0.68581929876693004 0.57402514854763476
		0 0.77117792060484569 0.29263548302419251
		0 0.80000000000000004 9.1848509936051484e-17
		0 0.77117792060484569 -0.29263548302419229
		0 0.68581929876693004 -0.57402514854763464
		0 0.54720441845381806 -0.83335534952940293
		0 0.36066017177982146 -1.0606601717798212
		0 0.13335534952940331 -1.247204418453818
		0 -0.12597485145236509 -1.38581929876693
		0 -0.40736451697580706 -1.4711779206048456
		0 -0.69999999999999973 -1.5
		0 -0.99263548302419247 -1.4711779206048456
		0 -1.2740251485476346 -1.3858192987669302
		0 -1.533355349529403 -1.2472044184538182
		0 -1.7606601717798211 -1.0606601717798214
		0 -1.9472044184538178 -0.83335534952940327
		0 -2.0858192987669297 -0.57402514854763553
		0 -2.1711779206048454 -0.29263548302419301
		0 -2.2000000000000002 -2.7554552980815448e-16
		0 -2.1711779206048458 0.29263548302419246
		0 -2.0858192987669302 0.57402514854763498
		0 -1.9472044184538182 0.83335534952940282
		0 -1.7606601717798214 1.060660171779821
		0 -1.5333553495294032 1.2472044184538178
		0 -1.2740251485476355 1.3858192987669298
		0 -0.99263548302419302 1.4711779206048454
		0 -0.70000000000000029 1.5
		;
createNode transform -n "RHindHoof_ZERO" -p "RHindCalf_CTRL";
	rename -uid "FC5A25DF-4A31-4E90-1903-C89D28145A97";
	setAttr ".t" -type "double3" 0 -8 1 ;
createNode transform -n "RHindHoof_CTRL" -p "RHindHoof_ZERO";
	rename -uid "D2353A7E-42E3-FE5B-B614-90B3FAD0FC2B";
createNode nurbsCurve -n "RHindHoof_CTRLShape" -p "RHindHoof_CTRL";
	rename -uid "D75C72BE-4948-3F2D-DA6A-4A8A08007CDE";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 -0.69999999999999996 1.5
		0 -0.40736451697580756 1.4711779206048456
		0 -0.12597485145236531 1.38581929876693
		0 0.13335534952940331 1.2472044184538178
		0 0.36066017177982146 1.0606601717798214
		0 0.54720441845381784 0.83335534952940349
		0 0.68581929876693004 0.57402514854763476
		0 0.77117792060484569 0.29263548302419251
		0 0.80000000000000004 9.1848509936051484e-17
		0 0.77117792060484569 -0.29263548302419229
		0 0.68581929876693004 -0.57402514854763464
		0 0.54720441845381806 -0.83335534952940293
		0 0.36066017177982146 -1.0606601717798212
		0 0.13335534952940331 -1.247204418453818
		0 -0.12597485145236509 -1.38581929876693
		0 -0.40736451697580706 -1.4711779206048456
		0 -0.69999999999999973 -1.5
		0 -0.99263548302419247 -1.4711779206048456
		0 -1.2740251485476346 -1.3858192987669302
		0 -1.533355349529403 -1.2472044184538182
		0 -1.7606601717798211 -1.0606601717798214
		0 -1.9472044184538178 -0.83335534952940327
		0 -2.0858192987669297 -0.57402514854763553
		0 -2.1711779206048454 -0.29263548302419301
		0 -2.2000000000000002 -2.7554552980815448e-16
		0 -2.1711779206048458 0.29263548302419246
		0 -2.0858192987669302 0.57402514854763498
		0 -1.9472044184538182 0.83335534952940282
		0 -1.7606601717798214 1.060660171779821
		0 -1.5333553495294032 1.2472044184538178
		0 -1.2740251485476355 1.3858192987669298
		0 -0.99263548302419302 1.4711779206048454
		0 -0.70000000000000029 1.5
		;
createNode transform -n "LHindLeg_ZERO" -p "HindLegs_CTRL";
	rename -uid "D61A5B2E-41A7-4AAB-ABF7-1592B9CD758D";
	setAttr ".t" -type "double3" -3 13 6 ;
createNode transform -n "LHindLeg_CTRL" -p "LHindLeg_ZERO";
	rename -uid "B74B4877-4476-9CC3-64B0-1697EB4876AE";
createNode nurbsCurve -n "LHindLeg_CTRLShape" -p "LHindLeg_CTRL";
	rename -uid "C38ACDF7-47E6-11F5-3640-FDA25F30259C";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 -0.69999999999999996 1.5
		0 -0.40736451697580756 1.4711779206048456
		0 -0.12597485145236531 1.38581929876693
		0 0.13335534952940331 1.2472044184538178
		0 0.36066017177982146 1.0606601717798214
		0 0.54720441845381784 0.83335534952940349
		0 0.68581929876693004 0.57402514854763476
		0 0.77117792060484569 0.29263548302419251
		0 0.80000000000000004 9.1848509936051484e-17
		0 0.77117792060484569 -0.29263548302419229
		0 0.68581929876693004 -0.57402514854763464
		0 0.54720441845381806 -0.83335534952940293
		0 0.36066017177982146 -1.0606601717798212
		0 0.13335534952940331 -1.247204418453818
		0 -0.12597485145236509 -1.38581929876693
		0 -0.40736451697580706 -1.4711779206048456
		0 -0.69999999999999973 -1.5
		0 -0.99263548302419247 -1.4711779206048456
		0 -1.2740251485476346 -1.3858192987669302
		0 -1.533355349529403 -1.2472044184538182
		0 -1.7606601717798211 -1.0606601717798214
		0 -1.9472044184538178 -0.83335534952940327
		0 -2.0858192987669297 -0.57402514854763553
		0 -2.1711779206048454 -0.29263548302419301
		0 -2.2000000000000002 -2.7554552980815448e-16
		0 -2.1711779206048458 0.29263548302419246
		0 -2.0858192987669302 0.57402514854763498
		0 -1.9472044184538182 0.83335534952940282
		0 -1.7606601717798214 1.060660171779821
		0 -1.5333553495294032 1.2472044184538178
		0 -1.2740251485476355 1.3858192987669298
		0 -0.99263548302419302 1.4711779206048454
		0 -0.70000000000000029 1.5
		;
createNode transform -n "LHindCalf_ZERO" -p "LHindLeg_CTRL";
	rename -uid "C915591A-4E30-A99F-6719-F8AF36C25083";
	setAttr ".t" -type "double3" 0 -3 1 ;
createNode transform -n "LHindCalf_CTRL" -p "LHindCalf_ZERO";
	rename -uid "DAB2AB5B-4E82-D222-864B-6DBDA7886380";
createNode nurbsCurve -n "LHindCalf_CTRLShape" -p "LHindCalf_CTRL";
	rename -uid "FF458660-4C3F-70FC-7EA0-C3B73855176B";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 -0.69999999999999996 1.5
		0 -0.40736451697580756 1.4711779206048456
		0 -0.12597485145236531 1.38581929876693
		0 0.13335534952940331 1.2472044184538178
		0 0.36066017177982146 1.0606601717798214
		0 0.54720441845381784 0.83335534952940349
		0 0.68581929876693004 0.57402514854763476
		0 0.77117792060484569 0.29263548302419251
		0 0.80000000000000004 9.1848509936051484e-17
		0 0.77117792060484569 -0.29263548302419229
		0 0.68581929876693004 -0.57402514854763464
		0 0.54720441845381806 -0.83335534952940293
		0 0.36066017177982146 -1.0606601717798212
		0 0.13335534952940331 -1.247204418453818
		0 -0.12597485145236509 -1.38581929876693
		0 -0.40736451697580706 -1.4711779206048456
		0 -0.69999999999999973 -1.5
		0 -0.99263548302419247 -1.4711779206048456
		0 -1.2740251485476346 -1.3858192987669302
		0 -1.533355349529403 -1.2472044184538182
		0 -1.7606601717798211 -1.0606601717798214
		0 -1.9472044184538178 -0.83335534952940327
		0 -2.0858192987669297 -0.57402514854763553
		0 -2.1711779206048454 -0.29263548302419301
		0 -2.2000000000000002 -2.7554552980815448e-16
		0 -2.1711779206048458 0.29263548302419246
		0 -2.0858192987669302 0.57402514854763498
		0 -1.9472044184538182 0.83335534952940282
		0 -1.7606601717798214 1.060660171779821
		0 -1.5333553495294032 1.2472044184538178
		0 -1.2740251485476355 1.3858192987669298
		0 -0.99263548302419302 1.4711779206048454
		0 -0.70000000000000029 1.5
		;
createNode transform -n "LHindHoof_ZERO" -p "LHindCalf_CTRL";
	rename -uid "83304603-4159-D2ED-1A1E-B5811C8284B0";
	setAttr ".t" -type "double3" 0 -8 1 ;
createNode transform -n "LHindHoof_CTRL" -p "LHindHoof_ZERO";
	rename -uid "EE0696A0-4CDB-B716-FF2A-E3A8784222C6";
createNode nurbsCurve -n "LHindHoof_CTRLShape" -p "LHindHoof_CTRL";
	rename -uid "06A665D8-4484-BBB8-E879-FFA4EBBBE708";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 -0.69999999999999996 1.5
		0 -0.40736451697580756 1.4711779206048456
		0 -0.12597485145236531 1.38581929876693
		0 0.13335534952940331 1.2472044184538178
		0 0.36066017177982146 1.0606601717798214
		0 0.54720441845381784 0.83335534952940349
		0 0.68581929876693004 0.57402514854763476
		0 0.77117792060484569 0.29263548302419251
		0 0.80000000000000004 9.1848509936051484e-17
		0 0.77117792060484569 -0.29263548302419229
		0 0.68581929876693004 -0.57402514854763464
		0 0.54720441845381806 -0.83335534952940293
		0 0.36066017177982146 -1.0606601717798212
		0 0.13335534952940331 -1.247204418453818
		0 -0.12597485145236509 -1.38581929876693
		0 -0.40736451697580706 -1.4711779206048456
		0 -0.69999999999999973 -1.5
		0 -0.99263548302419247 -1.4711779206048456
		0 -1.2740251485476346 -1.3858192987669302
		0 -1.533355349529403 -1.2472044184538182
		0 -1.7606601717798211 -1.0606601717798214
		0 -1.9472044184538178 -0.83335534952940327
		0 -2.0858192987669297 -0.57402514854763553
		0 -2.1711779206048454 -0.29263548302419301
		0 -2.2000000000000002 -2.7554552980815448e-16
		0 -2.1711779206048458 0.29263548302419246
		0 -2.0858192987669302 0.57402514854763498
		0 -1.9472044184538182 0.83335534952940282
		0 -1.7606601717798214 1.060660171779821
		0 -1.5333553495294032 1.2472044184538178
		0 -1.2740251485476355 1.3858192987669298
		0 -0.99263548302419302 1.4711779206048454
		0 -0.70000000000000029 1.5
		;
createNode joint -n "LHindLeg_IKJ" -p "HindLegs_CTRL";
	rename -uid "97178BE0-465C-7C07-010E-48A5FAE1BDEE";
	setAttr ".t" -type "double3" -3 13 6 ;
	setAttr ".ssc" no;
	setAttr ".ds" 2;
createNode joint -n "LHindCalf_IKJ" -p "LHindLeg_IKJ";
	rename -uid "DDE29EEC-4997-1212-3150-ECA28C2C2F04";
	setAttr ".t" -type "double3" 0 -3 1 ;
	setAttr ".ssc" no;
	setAttr ".ds" 2;
createNode joint -n "LHindHoof_IKJ" -p "LHindCalf_IKJ";
	rename -uid "2C11F8DC-4B6D-54DB-BE6A-FB97109EC29D";
	setAttr ".t" -type "double3" 0 -8 1 ;
	setAttr ".ssc" no;
	setAttr ".ds" 2;
createNode orientConstraint -n "LHindHoof_IKJ_orientConstraint1" -p "LHindHoof_IKJ";
	rename -uid "A55E7B22-4431-640E-459F-9FBB2D110F4E";
	addAttr -dcb 0 -ci true -k true -sn "w0" -ln "LHindIK_CTRLW0" -dv 1 -min 0 -at "double";
	setAttr -k on ".nds";
	setAttr -k off ".v";
	setAttr -k off ".tx";
	setAttr -k off ".ty";
	setAttr -k off ".tz";
	setAttr -k off ".rx";
	setAttr -k off ".ry";
	setAttr -k off ".rz";
	setAttr -k off ".sx";
	setAttr -k off ".sy";
	setAttr -k off ".sz";
	setAttr ".erp" yes;
	setAttr -k on ".w0";
createNode ikEffector -n "effector2" -p "LHindCalf_IKJ";
	rename -uid "B2733E17-4C94-B519-1993-B2B6E891285C";
	setAttr ".v" no;
	setAttr ".hd" yes;
createNode joint -n "RHindLeg_IKJ" -p "HindLegs_CTRL";
	rename -uid "D5169252-4D3F-D1D0-27D9-65A0BB38AE78";
	setAttr ".t" -type "double3" 3 13 5.5 ;
	setAttr ".ssc" no;
	setAttr ".ds" 2;
createNode joint -n "RHindCalf_IKJ" -p "RHindLeg_IKJ";
	rename -uid "282EB27C-477F-2437-B71F-AEBC78C005ED";
	setAttr ".t" -type "double3" 0 -3 1.5 ;
	setAttr ".ssc" no;
	setAttr ".ds" 2;
createNode joint -n "RHindHoof_IKJ" -p "RHindCalf_IKJ";
	rename -uid "AD24D7E2-4270-8631-92E5-30BF38AE2638";
	setAttr ".t" -type "double3" 0 -8 1 ;
	setAttr ".ssc" no;
	setAttr ".ds" 2;
createNode orientConstraint -n "RHindHoof_IKJ_orientConstraint1" -p "RHindHoof_IKJ";
	rename -uid "9FA0B350-4964-7D3D-05BF-5CB876CE63DC";
	addAttr -dcb 0 -ci true -k true -sn "w0" -ln "RHindIK_CTRLW0" -dv 1 -min 0 -at "double";
	setAttr -k on ".nds";
	setAttr -k off ".v";
	setAttr -k off ".tx";
	setAttr -k off ".ty";
	setAttr -k off ".tz";
	setAttr -k off ".rx";
	setAttr -k off ".ry";
	setAttr -k off ".rz";
	setAttr -k off ".sx";
	setAttr -k off ".sy";
	setAttr -k off ".sz";
	setAttr ".erp" yes;
	setAttr -k on ".w0";
createNode ikEffector -n "effector4" -p "RHindCalf_IKJ";
	rename -uid "6F3659D0-4C59-62BF-F4CA-AD894D277151";
	setAttr ".v" no;
	setAttr ".hd" yes;
createNode transform -n "Neck_ZERO" -p "BodyParts_CTRL";
	rename -uid "9CD08B87-4EF1-04B3-BE0A-82B590F47737";
	setAttr ".t" -type "double3" 0 3 -2 ;
createNode transform -n "Neck_CTRL" -p "Neck_ZERO";
	rename -uid "7D092D3B-48B6-AE16-3EB5-1EAF2E3D1BFE";
createNode nurbsCurve -n "Neck_CTRLShape" -p "Neck_CTRL";
	rename -uid "D6996DCA-4C21-4179-7603-BA9285FF3B03";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 17;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		4 1 0
		3.9231411216129217 1.780361288064513 0
		3.695518130045147 2.5307337294603593 0
		3.3258784492101809 3.2222809320784087 0
		2.8284271247461903 3.8284271247461903 0
		2.2222809320784092 4.3258784492101814 0
		1.5307337294603593 4.695518130045147 0
		0.78036128806451333 4.9231411216129217 0
		2.4492935982947064e-16 5 0
		-0.78036128806451277 4.9231411216129217 0
		-1.5307337294603589 4.695518130045147 0
		-2.2222809320784078 4.3258784492101814 0
		-2.8284271247461898 3.8284271247461903 0
		-3.3258784492101814 3.2222809320784087 0
		-3.695518130045147 2.5307337294603593 0
		-3.9231411216129217 1.7803612880645145 0
		-4 1.0000000000000004 0
		-3.9231411216129217 0.21963871193548656 0
		-3.6955181300451474 -0.53073372946035868 0
		-3.3258784492101818 -1.2222809320784078 0
		-2.8284271247461907 -1.8284271247461898 0
		-2.2222809320784087 -2.3258784492101809 0
		-1.5307337294603613 -2.6955181300451461 0
		-0.78036128806451466 -2.9231411216129213 0
		-7.3478807948841188e-16 -3 0
		0.78036128806451321 -2.9231411216129217 0
		1.53073372946036 -2.6955181300451465 0
		2.2222809320784074 -2.3258784492101818 0
		2.8284271247461894 -1.8284271247461907 0
		3.3258784492101809 -1.2222809320784087 0
		3.6955181300451461 -0.53073372946036157 0
		3.9231411216129213 0.21963871193548512 0
		4 0.999999999999999 0
		;
createNode transform -n "Head_ZERO" -p "Neck_CTRL";
	rename -uid "B8B354F1-4E8D-DCA8-AAC7-CE9315C19CDB";
	setAttr ".t" -type "double3" 0 4 -1 ;
createNode transform -n "Head_CTRL" -p "Head_ZERO";
	rename -uid "55883DFE-4352-6981-29AB-94B35B84FD97";
	addAttr -ci true -k true -sn "facePose" -ln "facePose" -min 0 -max 2 -en "Normal:Closed:Smile"
		-at "enum";
	addAttr -ci true -k true -sn "stabilize" -ln "stabilize" -min 0 -max 1 -at "double";
	setAttr -k on ".facePose";
	setAttr -k on ".stabilize";
createNode nurbsCurve -n "Head_CTRLShape" -p "Head_CTRL";
	rename -uid "172719DB-4792-5D4C-80CD-C49D31BA038E";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 17;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		7 5 -2
		6.865496962822613 5 -0.63436774588710221
		6.4671567275790069 5 0.67878402655562864
		5.820287286117817 5 1.8889916311372152
		4.9497474683058327 5 2.9497474683058327
		3.8889916311372161 5 3.820287286117817
		2.6787840265556291 5 4.4671567275790069
		1.3656322541128982 5 4.865496962822613
		4.2862637970157361e-16 5 5
		-1.3656322541128973 5 4.865496962822613
		-2.6787840265556282 5 4.4671567275790069
		-3.8889916311372135 5 3.8202872861178179
		-4.9497474683058318 5 2.9497474683058327
		-5.8202872861178179 5 1.8889916311372152
		-6.4671567275790069 5 0.67878402655562908
		-6.865496962822613 5 -0.63436774588709977
		-7 5 -1.9999999999999991
		-6.865496962822613 5 -3.3656322541128985
		-6.4671567275790078 5 -4.6787840265556273
		-5.8202872861178179 5 -5.8889916311372135
		-4.9497474683058336 5 -6.9497474683058318
		-3.8889916311372152 5 -7.820287286117817
		-2.6787840265556322 5 -8.4671567275790061
		-1.3656322541129007 5 -8.8654969628226112
		-1.2858791391047208e-15 5 -9
		1.365632254112898 5 -8.865496962822613
		2.67878402655563 5 -8.4671567275790061
		3.888991631137213 5 -7.8202872861178179
		4.9497474683058318 5 -6.9497474683058336
		5.820287286117817 5 -5.8889916311372152
		6.4671567275790061 5 -4.6787840265556326
		6.8654969628226121 5 -3.3656322541129011
		7 5 -2.0000000000000018
		;
createNode transform -n "Accessories_ZERO" -p "Head_CTRL";
	rename -uid "56E0E8FB-4AA8-6E69-D6CB-F39987F7F638";
	setAttr ".t" -type "double3" 0 7 -7.1999999999999993 ;
createNode transform -n "Accessories_CTRL" -p "Accessories_ZERO";
	rename -uid "FBD58825-453C-894A-E3F6-BA8564D78C59";
createNode transform -n "Top_ZERO" -p "Accessories_CTRL";
	rename -uid "B14A93FF-4A98-645E-AE0F-26B01168A295";
createNode transform -n "Top_CTRL" -p "Top_ZERO";
	rename -uid "99E3FCBE-4778-B45C-DBE8-3397B64BB0F6";
createNode transform -n "Horn_ZERO" -p "Top_CTRL";
	rename -uid "337A04E2-4796-D2E9-A19B-17925274FCB7";
createNode transform -n "Horn_CTRL" -p "Horn_ZERO";
	rename -uid "22345AD3-470E-1B7E-7F33-3A8711975481";
createNode nurbsCurve -n "Horn_CTRLShape" -p "Horn_CTRL";
	rename -uid "A072256C-4A4B-7584-68E9-D3A0C442EF04";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 17;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		1.5 3 -2
		1.4711779206048456 3 -1.7073645169758076
		1.38581929876693 3 -1.4259748514523654
		1.2472044184538178 3 -1.1666446504705967
		1.0606601717798214 3 -0.93933982822017859
		0.83335534952940349 3 -0.7527955815461822
		0.57402514854763476 3 -0.61418070123307
		0.29263548302419251 3 -0.52882207939515435
		9.1848509936051484e-17 3 -0.5
		-0.29263548302419229 3 -0.52882207939515435
		-0.57402514854763464 3 -0.61418070123307
		-0.83335534952940293 3 -0.75279558154618198
		-1.0606601717798212 3 -0.93933982822017859
		-1.247204418453818 3 -1.1666446504705967
		-1.38581929876693 3 -1.4259748514523651
		-1.4711779206048456 3 -1.7073645169758072
		-1.5 3 -1.9999999999999998
		-1.4711779206048456 3 -2.2926354830241924
		-1.3858192987669302 3 -2.5740251485476344
		-1.2472044184538182 3 -2.8333553495294028
		-1.0606601717798214 3 -3.060660171779821
		-0.83335534952940327 3 -3.2472044184538178
		-0.57402514854763553 3 -3.38581929876693
		-0.29263548302419301 3 -3.4711779206048456
		-2.7554552980815448e-16 3 -3.5
		0.29263548302419246 3 -3.4711779206048456
		0.57402514854763498 3 -3.38581929876693
		0.83335534952940282 3 -3.2472044184538182
		1.060660171779821 3 -3.0606601717798214
		1.2472044184538178 3 -2.8333553495294033
		1.3858192987669298 3 -2.5740251485476353
		1.4711779206048454 3 -2.2926354830241928
		1.5 3 -2.0000000000000004
		;
createNode transform -n "Ears_ZERO" -p "Top_CTRL";
	rename -uid "CA348D16-49E5-21F5-7CB2-CD89565E39C9";
	setAttr ".t" -type "double3" 0 -7 7.1999999999999993 ;
createNode transform -n "Ears_CTRL" -p "Ears_ZERO";
	rename -uid "9F203548-42BC-4374-8E24-A7B76C739FBD";
createNode transform -n "LeftEar_ZERO" -p "Ears_CTRL";
	rename -uid "BE7615E7-41BC-FBB4-3A33-29B811972AC2";
	setAttr ".t" -type "double3" -4 8 1 ;
createNode transform -n "LeftEar_CTRL" -p "LeftEar_ZERO";
	rename -uid "7AC4896E-4A5C-6F93-801B-8088C76B218C";
createNode nurbsCurve -n "LeftEar_CTRLShape" -p "LeftEar_CTRL";
	rename -uid "607AA180-497D-C2EF-5450-28A2E72E011D";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		1 2 0
		0.98078528040323043 2.1950903220161284 0
		0.92387953251128674 2.3826834323650896 0
		0.83146961230254524 2.5555702330196022 0
		0.70710678118654757 2.7071067811865475 0
		0.55557023301960229 2.8314696123025453 0
		0.38268343236508984 2.923879532511287 0
		0.19509032201612833 2.9807852804032304 0
		6.123233995736766e-17 3 0
		-0.19509032201612819 2.9807852804032304 0
		-0.38268343236508973 2.923879532511287 0
		-0.55557023301960196 2.8314696123025453 0
		-0.70710678118654746 2.7071067811865475 0
		-0.83146961230254535 2.5555702330196022 0
		-0.92387953251128674 2.3826834323650901 0
		-0.98078528040323043 2.1950903220161284 0
		-1 2 0
		-0.98078528040323043 1.8049096779838716 0
		-0.92387953251128685 1.6173165676349104 0
		-0.83146961230254546 1.444429766980398 0
		-0.70710678118654768 1.2928932188134525 0
		-0.55557023301960218 1.1685303876974547 0
		-0.38268343236509034 1.0761204674887135 0
		-0.19509032201612866 1.0192147195967696 0
		-1.8369701987210297e-16 1 0
		0.1950903220161283 1.0192147195967696 0
		0.38268343236509 1.0761204674887135 0
		0.55557023301960184 1.1685303876974547 0
		0.70710678118654735 1.2928932188134523 0
		0.83146961230254524 1.4444297669803978 0
		0.92387953251128652 1.6173165676349095 0
		0.98078528040323032 1.8049096779838714 0
		1 1.9999999999999998 0
		;
createNode transform -n "RightEar_ZERO" -p "Ears_CTRL";
	rename -uid "CEF3142E-4CB8-1C06-2FF3-A5B1DCFD0D90";
	setAttr ".t" -type "double3" 4 8 1 ;
createNode transform -n "RightEar_CTRL" -p "RightEar_ZERO";
	rename -uid "966FBF81-4958-A152-CB4F-5DB426124774";
createNode nurbsCurve -n "RightEar_CTRLShape" -p "RightEar_CTRL";
	rename -uid "03371461-44AF-E422-6B85-FBA9AE15D47D";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		1 2 0
		0.98078528040323043 2.1950903220161284 0
		0.92387953251128674 2.3826834323650896 0
		0.83146961230254524 2.5555702330196022 0
		0.70710678118654757 2.7071067811865475 0
		0.55557023301960229 2.8314696123025453 0
		0.38268343236508984 2.923879532511287 0
		0.19509032201612833 2.9807852804032304 0
		6.123233995736766e-17 3 0
		-0.19509032201612819 2.9807852804032304 0
		-0.38268343236508973 2.923879532511287 0
		-0.55557023301960196 2.8314696123025453 0
		-0.70710678118654746 2.7071067811865475 0
		-0.83146961230254535 2.5555702330196022 0
		-0.92387953251128674 2.3826834323650901 0
		-0.98078528040323043 2.1950903220161284 0
		-1 2 0
		-0.98078528040323043 1.8049096779838716 0
		-0.92387953251128685 1.6173165676349104 0
		-0.83146961230254546 1.444429766980398 0
		-0.70710678118654768 1.2928932188134525 0
		-0.55557023301960218 1.1685303876974547 0
		-0.38268343236509034 1.0761204674887135 0
		-0.19509032201612866 1.0192147195967696 0
		-1.8369701987210297e-16 1 0
		0.1950903220161283 1.0192147195967696 0
		0.38268343236509 1.0761204674887135 0
		0.55557023301960184 1.1685303876974547 0
		0.70710678118654735 1.2928932188134523 0
		0.83146961230254524 1.4444297669803978 0
		0.92387953251128652 1.6173165676349095 0
		0.98078528040323032 1.8049096779838714 0
		1 1.9999999999999998 0
		;
createNode transform -n "Mane_ZERO" -p "Top_CTRL";
	rename -uid "C370B66B-4737-310A-5CA8-7B98C999AC21";
	setAttr ".t" -type "double3" 0 -7 7.1999999999999993 ;
createNode transform -n "Mane_CTRL" -p "Mane_ZERO";
	rename -uid "ACD30C26-43D6-BBE6-B7DB-DE85073A70CD";
createNode transform -n "FrontMane_ZERO" -p "Mane_CTRL";
	rename -uid "38AFCC3B-46BC-2F56-00D0-17832717B740";
createNode transform -n "FrontMane_CTRL" -p "FrontMane_ZERO";
	rename -uid "88787596-481E-0569-3A4F-8EAD215297AB";
createNode nurbsCurve -n "FrontMane_CTRLShape" -p "FrontMane_CTRL";
	rename -uid "1A4E14E4-485F-33A1-F043-18BA59C7BAA5";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 9;
	setAttr ".cc" -type "nurbsCurve"
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		6 13 -4
		5.8847116824193826 13 -2.8294580679032304
		5.54327719506772 13 -1.7038994058094614
		4.9888176738152712 13 -0.66657860188238693
		4.2426406871192857 13 0.24264068711928566
		3.333421398117614 13 0.98881767381527119
		2.296100594190539 13 1.54327719506772
		1.17054193209677 13 1.8847116824193826
		3.6739403974420594e-16 13 2
		-1.1705419320967692 13 1.8847116824193826
		-2.2961005941905386 13 1.54327719506772
		-3.3334213981176117 13 0.98881767381527208
		-4.2426406871192848 13 0.24264068711928566
		-4.9888176738152721 13 -0.66657860188238693
		-5.54327719506772 13 -1.7038994058094605
		-5.8847116824193826 13 -2.8294580679032286
		-6 13 -3.9999999999999991
		-5.8847116824193826 13 -5.1705419320967696
		-5.5432771950677209 13 -6.2961005941905377
		-4.988817673815273 13 -7.3334213981176113
		-4.2426406871192857 13 -8.2426406871192839
		-3.3334213981176131 13 -8.9888176738152712
		-2.2961005941905421 13 -9.54327719506772
		-1.170541932096772 13 -9.8847116824193826
		-1.1021821192326179e-15 13 -10
		1.1705419320967698 13 -9.8847116824193826
		2.2961005941905399 13 -9.54327719506772
		3.3334213981176113 13 -8.988817673815273
		4.2426406871192839 13 -8.2426406871192857
		4.9888176738152712 13 -7.3334213981176131
		5.5432771950677191 13 -6.2961005941905421
		5.8847116824193817 13 -5.1705419320967723
		6 13 -4.0000000000000018
		;
createNode transform -n "BackMane_ZERO" -p "Mane_CTRL";
	rename -uid "C891783A-4326-B943-A688-5B9D4FE69E33";
createNode transform -n "BackMane_CTRL" -p "BackMane_ZERO";
	rename -uid "8DA7C565-4305-0C73-FAC3-BC8A07B0A452";
createNode nurbsCurve -n "BackMane_CTRLShape" -p "BackMane_CTRL";
	rename -uid "D8DC3379-463C-EFE7-1465-3BB1A3A0F147";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 9;
	setAttr ".cc" -type "nurbsCurve"
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		0 5 7.8999999999999995
		0 5.6437980626532234 7.8365914253306599
		0 6.2628553268047966 7.6488024572872462
		0 6.8333817689646867 7.3438497205983992
		0 7.3334523779156067 6.9334523779156063
		0 7.7438497205983996 6.4333817689646873
		0 8.0488024572872465 5.8628553268047963
		0 8.2365914253306602 5.243798062653223
		0 8.3000000000000007 4.5999999999999996
		0 8.2365914253306602 3.9562019373467767
		0 8.0488024572872465 3.3371446731952039
		0 7.7438497205983996 2.7666182310353133
		0 7.3334523779156067 2.266547622084393
		0 6.8333817689646867 1.8561502794016
		0 6.2628553268047966 1.5511975427127536
		0 5.6437980626532243 1.3634085746693394
		0 5 1.2999999999999998
		0 4.3562019373467766 1.3634085746693394
		0 3.7371446731952043 1.5511975427127531
		0 3.1666182310353137 1.8561502794015996
		0 2.6665476220843933 2.2665476220843925
		0 2.2561502794016008 2.7666182310353125
		0 1.9511975427127548 3.3371446731952017
		0 1.7634085746693402 3.9562019373467749
		0 1.7000000000000002 4.5999999999999988
		0 1.7634085746693398 5.243798062653223
		0 1.9511975427127544 5.8628553268047963
		0 2.2561502794016 6.4333817689646855
		0 2.6665476220843929 6.9334523779156054
		0 3.1666182310353128 7.3438497205983992
		0 3.7371446731952016 7.6488024572872444
		0 4.3562019373467749 7.8365914253306599
		0 4.9999999999999991 7.8999999999999995
		;
createNode transform -n "Front_ZERO" -p "Accessories_CTRL";
	rename -uid "160309E7-40CE-ADCE-AFBF-A9B86B046878";
	setAttr ".t" -type "double3" 0.4 -4.125 1.0499999999999989 ;
createNode transform -n "Front_CTRL" -p "Front_ZERO";
	rename -uid "8800049B-4A8D-8B30-718D-529E9314A27C";
createNode transform -n "Nose_ZERO" -p "Front_CTRL";
	rename -uid "D3A164A1-471C-241D-A28B-229DC7862E07";
createNode transform -n "Nose_CTRL" -p "Nose_ZERO";
	rename -uid "7970A7DA-465B-14ED-7DD8-12ACE10055C6";
createNode nurbsCurve -n "Nose_CTRLShape" -p "Nose_CTRL";
	rename -uid "B069D178-4778-ED5A-0BA5-94ABBB908F27";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 17;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		1.3999999999999999 0 -1
		1.3730993925645225 0.27312645082257953 -1
		1.2934313455158013 0.53575680531112568 -1
		1.1640574572235634 0.77779832622744305 -1
		0.98994949366116658 0.98994949366116658 -1
		0.77779832622744316 1.1640574572235634 -1
		0.53575680531112568 1.2934313455158013 -1
		0.27312645082257964 1.3730993925645225 -1
		8.572527594031472e-17 1.3999999999999999 -1
		-0.27312645082257947 1.3730993925645225 -1
		-0.53575680531112557 1.2934313455158013 -1
		-0.77779832622744272 1.1640574572235634 -1
		-0.98994949366116636 0.98994949366116658 -1
		-1.1640574572235634 0.77779832622744305 -1
		-1.2934313455158013 0.53575680531112579 -1
		-1.3730993925645225 0.27312645082258002 -1
		-1.3999999999999999 1.7145055188062944e-16 -1
		-1.3730993925645225 -0.27312645082257969 -1
		-1.2934313455158015 -0.53575680531112546 -1
		-1.1640574572235636 -0.77779832622744272 -1
		-0.98994949366116669 -0.98994949366116636 -1
		-0.77779832622744305 -1.1640574572235634 -1
		-0.53575680531112646 -1.2934313455158011 -1
		-0.27312645082258014 -1.3730993925645223 -1
		-2.5717582782094415e-16 -1.3999999999999999 -1
		0.27312645082257958 -1.3730993925645225 -1
		0.53575680531112602 -1.2934313455158013 -1
		0.77779832622744249 -1.1640574572235636 -1
		0.98994949366116625 -0.98994949366116669 -1
		1.1640574572235634 -0.77779832622744305 -1
		1.2934313455158011 -0.53575680531112646 -1
		1.3730993925645223 -0.27312645082258019 -1
		1.3999999999999999 -3.4290110376125888e-16 -1
		;
createNode transform -n "Face_ZERO" -p "Front_CTRL";
	rename -uid "CF04B12C-47BF-C8F7-0A5A-50972C611130";
	setAttr ".t" -type "double3" -0.4 -2.875 6.15 ;
createNode transform -n "Face_CTRL" -p "Face_ZERO";
	rename -uid "27BBBDDE-4E25-2BDB-4252-DCBA54D0BCAC";
createNode transform -n "Emotions_ZERO" -p "Face_CTRL";
	rename -uid "3DCE4330-4B51-D85D-1C07-BC8CEA266A81";
createNode transform -n "Emotions_CTRL" -p "Emotions_ZERO";
	rename -uid "E0F51537-4E83-FF7A-D419-6E92AC6A7DC9";
createNode transform -n "emot_ZERO" -p "Emotions_CTRL";
	rename -uid "864DDBBB-48F2-AF3E-B685-C793136DD23A";
createNode transform -n "emot_CTRL" -p "emot_ZERO";
	rename -uid "0E4B695C-41D9-B575-3F5C-02BC39074C9D";
createNode transform -n "Common_ZERO" -p "emot_CTRL";
	rename -uid "A23F1AFB-401C-E729-F6E2-F29FA8579C47";
createNode transform -n "Common_CTRL" -p "Common_ZERO";
	rename -uid "4250F2CF-494E-2604-BE85-5B9434AD0D1A";
createNode transform -n "CommonFace_ZERO" -p "Common_CTRL";
	rename -uid "0E2A62A1-4F36-F578-1706-718C847B91FC";
createNode transform -n "CommonFace_CTRL" -p "CommonFace_ZERO";
	rename -uid "5D277AD1-427B-6FC8-EFD6-0CB35E9394B2";
createNode transform -n "leye_ZERO" -p "CommonFace_CTRL";
	rename -uid "5C9A2054-4BFD-C755-DD17-EE9DEC397ABD";
	setAttr ".t" -type "double3" -1.5 4.3999999999999986 -6.6 ;
createNode transform -n "leye_CTRL" -p "leye_ZERO";
	rename -uid "CA2E3888-4D3A-A101-9205-DDB387FA3881";
createNode nurbsCurve -n "leye_CTRLShape" -p "leye_CTRL";
	rename -uid "A80C0FBD-46EE-96F6-A9F4-2587AC26635E";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		-2.2000000000000002 0 0
		-2.2153717756774158 0.15607225761290261 0
		-2.2608963739909704 0.30614674589207186 0
		-2.3348243101579635 0.44445618641568174 0
		-2.4343145750507618 0.56568542494923812 0
		-2.5555438135843183 0.66517568984203623 0
		-2.6938532541079283 0.73910362600902946 0
		-2.8439277423870974 0.78462822432258439 0
		-3 0.80000000000000004 0
		-3.1560722576129026 0.78462822432258439 0
		-3.3061467458920717 0.73910362600902946 0
		-3.4444561864156817 0.66517568984203634 0
		-3.5656854249492378 0.56568542494923812 0
		-3.6651756898420365 0.44445618641568174 0
		-3.7391036260090296 0.30614674589207191 0
		-3.7846282243225842 0.15607225761290289 0
		-3.7999999999999998 9.7971743931788262e-17 0
		-3.7846282243225842 -0.15607225761290269 0
		-3.7391036260090296 -0.30614674589207175 0
		-3.6651756898420365 -0.44445618641568158 0
		-3.5656854249492382 -0.56568542494923801 0
		-3.4444561864156817 -0.66517568984203623 0
		-3.3061467458920721 -0.73910362600902924 0
		-3.156072257612903 -0.78462822432258428 0
		-3 -0.80000000000000004 0
		-2.8439277423870974 -0.78462822432258439 0
		-2.6938532541079279 -0.73910362600902935 0
		-2.5555438135843183 -0.66517568984203645 0
		-2.4343145750507622 -0.56568542494923812 0
		-2.3348243101579635 -0.44445618641568174 0
		-2.2608963739909709 -0.30614674589207236 0
		-2.2153717756774158 -0.156072257612903 0
		-2.2000000000000002 -1.9594348786357652e-16 0
		;
createNode transform -n "reye_ZERO" -p "CommonFace_CTRL";
	rename -uid "0B594E48-46BB-471A-AD47-73837CD5D04A";
	setAttr ".t" -type "double3" 1.3 4.6000000000000014 -6.5 ;
createNode transform -n "reye_CTRL" -p "reye_ZERO";
	rename -uid "69814EDD-4F78-F7D6-5E29-3CBC009395FE";
createNode nurbsCurve -n "reye_CTRLShape" -p "reye_CTRL";
	rename -uid "57AE1B6D-4A72-4ACF-061A-F4BBBF2342FE";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		3.7999999999999998 0 0
		3.7846282243225842 0.15607225761290261 0
		3.7391036260090296 0.30614674589207186 0
		3.6651756898420365 0.44445618641568174 0
		3.5656854249492382 0.56568542494923812 0
		3.4444561864156817 0.66517568984203623 0
		3.3061467458920717 0.73910362600902946 0
		3.1560722576129026 0.78462822432258439 0
		3 0.80000000000000004 0
		2.8439277423870974 0.78462822432258439 0
		2.6938532541079283 0.73910362600902946 0
		2.5555438135843183 0.66517568984203634 0
		2.4343145750507622 0.56568542494923812 0
		2.3348243101579635 0.44445618641568174 0
		2.2608963739909704 0.30614674589207191 0
		2.2153717756774158 0.15607225761290289 0
		2.2000000000000002 9.7971743931788262e-17 0
		2.2153717756774158 -0.15607225761290269 0
		2.2608963739909704 -0.30614674589207175 0
		2.3348243101579635 -0.44445618641568158 0
		2.4343145750507618 -0.56568542494923801 0
		2.5555438135843183 -0.66517568984203623 0
		2.6938532541079279 -0.73910362600902924 0
		2.843927742387097 -0.78462822432258428 0
		3 -0.80000000000000004 0
		3.1560722576129026 -0.78462822432258439 0
		3.3061467458920721 -0.73910362600902935 0
		3.4444561864156817 -0.66517568984203645 0
		3.5656854249492378 -0.56568542494923812 0
		3.6651756898420365 -0.44445618641568174 0
		3.7391036260090291 -0.30614674589207236 0
		3.7846282243225842 -0.156072257612903 0
		3.7999999999999998 -1.9594348786357652e-16 0
		;
createNode transform -n "Smeile_ZERO" -p "Common_CTRL";
	rename -uid "482FD431-4BF6-C1B1-1EAC-D7B2B06A8B1F";
createNode transform -n "Smeile_CTRL" -p "Smeile_ZERO";
	rename -uid "227E1583-407F-3BD1-E32E-0F87B88AC29B";
createNode transform -n "close_ZERO" -p "Common_CTRL";
	rename -uid "198B648C-4348-A7D5-5C9C-56A8786856AE";
createNode transform -n "close_CTRL" -p "close_ZERO";
	rename -uid "9DA8DC45-4A64-9574-242B-FEAE35B7D6F5";
createNode transform -n "LFrontIK_ZERO" -p "Root_CTRL";
	rename -uid "4E825DDE-4248-AC5A-784A-34AFF17CA7F3";
	setAttr ".t" -type "double3" -2.5 3 -7.5 ;
createNode transform -n "LFrontIK_CTRL" -p "LFrontIK_ZERO";
	rename -uid "4647B30C-4A86-B3A7-C333-2EB13B88922F";
	addAttr -ci true -k true -sn "ikBlend" -ln "ikBlend" -min 0 -max 1 -at "double";
	addAttr -ci true -k true -sn "hoofFit" -ln "hoofFit" -dv 1 -min 0 -max 1 -at "double";
	setAttr -k on ".ikBlend";
	setAttr -k on ".hoofFit";
createNode nurbsCurve -n "LFrontIK_CTRLShape" -p "LFrontIK_CTRL";
	rename -uid "51BE2DD1-4D7E-084E-388B-30A21DF923B9";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		2.5 -1.5 0
		2.4519632010080761 -1.5 0.48772580504032059
		2.309698831278217 -1.5 0.95670858091272448
		2.0786740307563631 -1.5 1.3889255825490054
		1.7677669529663689 -1.5 1.7677669529663689
		1.3889255825490057 -1.5 2.0786740307563631
		0.95670858091272459 -1.5 2.309698831278217
		0.48772580504032081 -1.5 2.4519632010080761
		1.5308084989341916e-16 -1.5 2.5
		-0.48772580504032048 -1.5 2.4519632010080761
		-0.95670858091272426 -1.5 2.309698831278217
		-1.388925582549005 -1.5 2.0786740307563631
		-1.7677669529663687 -1.5 1.7677669529663689
		-2.0786740307563631 -1.5 1.3889255825490054
		-2.309698831278217 -1.5 0.9567085809127247
		-2.4519632010080761 -1.5 0.48772580504032154
		-2.5 -1.5 3.0616169978683831e-16
		-2.4519632010080761 -1.5 -0.48772580504032093
		-2.309698831278217 -1.5 -0.95670858091272415
		-2.0786740307563636 -1.5 -1.388925582549005
		-1.7677669529663693 -1.5 -1.7677669529663687
		-1.3889255825490054 -1.5 -2.0786740307563631
		-0.95670858091272581 -1.5 -2.3096988312782161
		-0.48772580504032165 -1.5 -2.4519632010080756
		-4.592425496802574e-16 -1.5 -2.5
		0.48772580504032076 -1.5 -2.4519632010080761
		0.95670858091272504 -1.5 -2.3096988312782165
		1.3889255825490046 -1.5 -2.0786740307563636
		1.7677669529663684 -1.5 -1.7677669529663693
		2.0786740307563631 -1.5 -1.3889255825490054
		2.3096988312782161 -1.5 -0.95670858091272604
		2.4519632010080756 -1.5 -0.48772580504032181
		2.5 -1.5 -6.1232339957367663e-16
		;
createNode transform -n "LFrontPole_ZERO" -p "Root_CTRL";
	rename -uid "7897595F-461F-555F-7BF2-75B2BEC7B16C";
	setAttr ".t" -type "double3" 0.42449769951347704 6.8805750432484292 2.4376656115149604 ;
createNode transform -n "LFrontPole_CTRL" -p "LFrontPole_ZERO";
	rename -uid "13FA847A-4E7E-01FD-DE8A-2A89868F395B";
createNode nurbsCurve -n "LFrontPole_CTRLShape" -p "LFrontPole_CTRL";
	rename -uid "EEF115E9-4AE7-6AD2-55FE-E0B75673235D";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 8 0 no 3
		9 0 1 2 3 4 5 6 7 8
		9
		0 0 0.80000000000000004
		0.80000000000000004 0 0
		0 0 -0.80000000000000004
		-0.80000000000000004 0 0
		0 0 0.80000000000000004
		0 0.80000000000000004 0
		0 0 -0.80000000000000004
		0 -0.80000000000000004 0
		0 0 0.80000000000000004
		;
createNode transform -n "LHindIK_ZERO" -p "Root_CTRL";
	rename -uid "73B93F25-4EC6-8C3E-B27C-28A851805819";
	setAttr ".t" -type "double3" -3 2 6 ;
createNode transform -n "LHindIK_CTRL" -p "LHindIK_ZERO";
	rename -uid "2FE6DD95-4905-5FB9-EC1A-B993681D3668";
	addAttr -ci true -k true -sn "ikBlend" -ln "ikBlend" -min 0 -max 1 -at "double";
	addAttr -ci true -k true -sn "hoofFit" -ln "hoofFit" -dv 1 -min 0 -max 1 -at "double";
	setAttr -k on ".ikBlend";
	setAttr -k on ".hoofFit";
createNode nurbsCurve -n "LHindIK_CTRLShape" -p "LHindIK_CTRL";
	rename -uid "559AF5AA-4333-5D84-9774-299DC11F6D22";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		2.5 -1.5 0
		2.4519632010080761 -1.5 0.48772580504032059
		2.309698831278217 -1.5 0.95670858091272448
		2.0786740307563631 -1.5 1.3889255825490054
		1.7677669529663689 -1.5 1.7677669529663689
		1.3889255825490057 -1.5 2.0786740307563631
		0.95670858091272459 -1.5 2.309698831278217
		0.48772580504032081 -1.5 2.4519632010080761
		1.5308084989341916e-16 -1.5 2.5
		-0.48772580504032048 -1.5 2.4519632010080761
		-0.95670858091272426 -1.5 2.309698831278217
		-1.388925582549005 -1.5 2.0786740307563631
		-1.7677669529663687 -1.5 1.7677669529663689
		-2.0786740307563631 -1.5 1.3889255825490054
		-2.309698831278217 -1.5 0.9567085809127247
		-2.4519632010080761 -1.5 0.48772580504032154
		-2.5 -1.5 3.0616169978683831e-16
		-2.4519632010080761 -1.5 -0.48772580504032093
		-2.309698831278217 -1.5 -0.95670858091272415
		-2.0786740307563636 -1.5 -1.388925582549005
		-1.7677669529663693 -1.5 -1.7677669529663687
		-1.3889255825490054 -1.5 -2.0786740307563631
		-0.95670858091272581 -1.5 -2.3096988312782161
		-0.48772580504032165 -1.5 -2.4519632010080756
		-4.592425496802574e-16 -1.5 -2.5
		0.48772580504032076 -1.5 -2.4519632010080761
		0.95670858091272504 -1.5 -2.3096988312782165
		1.3889255825490046 -1.5 -2.0786740307563636
		1.7677669529663684 -1.5 -1.7677669529663693
		2.0786740307563631 -1.5 -1.3889255825490054
		2.3096988312782161 -1.5 -0.95670858091272604
		2.4519632010080756 -1.5 -0.48772580504032181
		2.5 -1.5 -6.1232339957367663e-16
		;
createNode transform -n "LHindPole_ZERO" -p "Root_CTRL";
	rename -uid "86E00B24-4758-8985-A81B-BAB5BEA73391";
	setAttr ".t" -type "double3" -3 11.609968943799853 13.854829190899167 ;
createNode transform -n "LHindPole_CTRL" -p "LHindPole_ZERO";
	rename -uid "5390A5C8-483B-3AB9-A419-9DBA70E00648";
createNode nurbsCurve -n "LHindPole_CTRLShape" -p "LHindPole_CTRL";
	rename -uid "E4BCAB57-4AC1-FEE4-92FD-CD8B712F617A";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 6;
	setAttr ".cc" -type "nurbsCurve" 
		1 8 0 no 3
		9 0 1 2 3 4 5 6 7 8
		9
		0 0 0.80000000000000004
		0.80000000000000004 0 0
		0 0 -0.80000000000000004
		-0.80000000000000004 0 0
		0 0 0.80000000000000004
		0 0.80000000000000004 0
		0 0 -0.80000000000000004
		0 -0.80000000000000004 0
		0 0 0.80000000000000004
		;
createNode transform -n "RFrontIK_ZERO" -p "Root_CTRL";
	rename -uid "A96AF6C7-403E-3AA3-8590-6788C1EF3A39";
	setAttr ".t" -type "double3" 2.5 3 -7.5 ;
createNode transform -n "RFrontIK_CTRL" -p "RFrontIK_ZERO";
	rename -uid "999CF890-44D8-62A7-B8A6-E487F9F6C039";
	addAttr -ci true -k true -sn "ikBlend" -ln "ikBlend" -min 0 -max 1 -at "double";
	addAttr -ci true -k true -sn "hoofFit" -ln "hoofFit" -dv 1 -min 0 -max 1 -at "double";
	setAttr -k on ".ikBlend";
	setAttr -k on ".hoofFit";
createNode nurbsCurve -n "RFrontIK_CTRLShape" -p "RFrontIK_CTRL";
	rename -uid "4C71B53B-4C5F-3C30-C6FE-AF811546B110";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		2.5 -1.5 0
		2.4519632010080761 -1.5 0.48772580504032059
		2.309698831278217 -1.5 0.95670858091272448
		2.0786740307563631 -1.5 1.3889255825490054
		1.7677669529663689 -1.5 1.7677669529663689
		1.3889255825490057 -1.5 2.0786740307563631
		0.95670858091272459 -1.5 2.309698831278217
		0.48772580504032081 -1.5 2.4519632010080761
		1.5308084989341916e-16 -1.5 2.5
		-0.48772580504032048 -1.5 2.4519632010080761
		-0.95670858091272426 -1.5 2.309698831278217
		-1.388925582549005 -1.5 2.0786740307563631
		-1.7677669529663687 -1.5 1.7677669529663689
		-2.0786740307563631 -1.5 1.3889255825490054
		-2.309698831278217 -1.5 0.9567085809127247
		-2.4519632010080761 -1.5 0.48772580504032154
		-2.5 -1.5 3.0616169978683831e-16
		-2.4519632010080761 -1.5 -0.48772580504032093
		-2.309698831278217 -1.5 -0.95670858091272415
		-2.0786740307563636 -1.5 -1.388925582549005
		-1.7677669529663693 -1.5 -1.7677669529663687
		-1.3889255825490054 -1.5 -2.0786740307563631
		-0.95670858091272581 -1.5 -2.3096988312782161
		-0.48772580504032165 -1.5 -2.4519632010080756
		-4.592425496802574e-16 -1.5 -2.5
		0.48772580504032076 -1.5 -2.4519632010080761
		0.95670858091272504 -1.5 -2.3096988312782165
		1.3889255825490046 -1.5 -2.0786740307563636
		1.7677669529663684 -1.5 -1.7677669529663693
		2.0786740307563631 -1.5 -1.3889255825490054
		2.3096988312782161 -1.5 -0.95670858091272604
		2.4519632010080756 -1.5 -0.48772580504032181
		2.5 -1.5 -6.1232339957367663e-16
		;
createNode transform -n "RFrontPole_ZERO" -p "Root_CTRL";
	rename -uid "26CA37B1-4C53-50F4-118D-D99E7B42F97E";
	setAttr ".t" -type "double3" -0.42449769951347704 6.8805750432484292 2.4376656115149604 ;
createNode transform -n "RFrontPole_CTRL" -p "RFrontPole_ZERO";
	rename -uid "EB8557DA-4248-8E9F-4457-898E63D3EEDD";
createNode nurbsCurve -n "RFrontPole_CTRLShape" -p "RFrontPole_CTRL";
	rename -uid "EC92E44A-4D8E-D5F7-BEAC-988A352B2F21";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 8 0 no 3
		9 0 1 2 3 4 5 6 7 8
		9
		0 0 0.80000000000000004
		0.80000000000000004 0 0
		0 0 -0.80000000000000004
		-0.80000000000000004 0 0
		0 0 0.80000000000000004
		0 0.80000000000000004 0
		0 0 -0.80000000000000004
		0 -0.80000000000000004 0
		0 0 0.80000000000000004
		;
createNode transform -n "RHindIK_ZERO" -p "Root_CTRL";
	rename -uid "5C6CF891-431A-1573-234F-A2AE5B50F3D2";
	setAttr ".t" -type "double3" 3 2 6 ;
createNode transform -n "RHindIK_CTRL" -p "RHindIK_ZERO";
	rename -uid "94F011CF-49B3-A3FB-3A67-0C8413E296D6";
	addAttr -ci true -k true -sn "ikBlend" -ln "ikBlend" -min 0 -max 1 -at "double";
	addAttr -ci true -k true -sn "hoofFit" -ln "hoofFit" -dv 1 -min 0 -max 1 -at "double";
	setAttr -k on ".ikBlend";
	setAttr -k on ".hoofFit";
createNode nurbsCurve -n "RHindIK_CTRLShape" -p "RHindIK_CTRL";
	rename -uid "3A9BBF37-4922-6588-76C4-49A615362838";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 32 0 no 3
		33 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27
		 28 29 30 31 32
		33
		2.5 -1.5 0
		2.4519632010080761 -1.5 0.48772580504032059
		2.309698831278217 -1.5 0.95670858091272448
		2.0786740307563631 -1.5 1.3889255825490054
		1.7677669529663689 -1.5 1.7677669529663689
		1.3889255825490057 -1.5 2.0786740307563631
		0.95670858091272459 -1.5 2.309698831278217
		0.48772580504032081 -1.5 2.4519632010080761
		1.5308084989341916e-16 -1.5 2.5
		-0.48772580504032048 -1.5 2.4519632010080761
		-0.95670858091272426 -1.5 2.309698831278217
		-1.388925582549005 -1.5 2.0786740307563631
		-1.7677669529663687 -1.5 1.7677669529663689
		-2.0786740307563631 -1.5 1.3889255825490054
		-2.309698831278217 -1.5 0.9567085809127247
		-2.4519632010080761 -1.5 0.48772580504032154
		-2.5 -1.5 3.0616169978683831e-16
		-2.4519632010080761 -1.5 -0.48772580504032093
		-2.309698831278217 -1.5 -0.95670858091272415
		-2.0786740307563636 -1.5 -1.388925582549005
		-1.7677669529663693 -1.5 -1.7677669529663687
		-1.3889255825490054 -1.5 -2.0786740307563631
		-0.95670858091272581 -1.5 -2.3096988312782161
		-0.48772580504032165 -1.5 -2.4519632010080756
		-4.592425496802574e-16 -1.5 -2.5
		0.48772580504032076 -1.5 -2.4519632010080761
		0.95670858091272504 -1.5 -2.3096988312782165
		1.3889255825490046 -1.5 -2.0786740307563636
		1.7677669529663684 -1.5 -1.7677669529663693
		2.0786740307563631 -1.5 -1.3889255825490054
		2.3096988312782161 -1.5 -0.95670858091272604
		2.4519632010080756 -1.5 -0.48772580504032181
		2.5 -1.5 -6.1232339957367663e-16
		;
createNode transform -n "RHindPole_ZERO" -p "Root_CTRL";
	rename -uid "679417E2-4376-BF92-F354-68A2207E9FA7";
	setAttr ".t" -type "double3" 3 11.994589932300723 13.776195702123138 ;
createNode transform -n "RHindPole_CTRL" -p "RHindPole_ZERO";
	rename -uid "0DF6E661-481C-E469-08AE-9E947E87574E";
createNode nurbsCurve -n "RHindPole_CTRLShape" -p "RHindPole_CTRL";
	rename -uid "B8756BE1-4D19-DC1E-DDAF-3E9F05830F19";
	setAttr -k off ".v";
	setAttr ".ove" yes;
	setAttr ".ovc" 13;
	setAttr ".cc" -type "nurbsCurve" 
		1 8 0 no 3
		9 0 1 2 3 4 5 6 7 8
		9
		0 0 0.80000000000000004
		0.80000000000000004 0 0
		0 0 -0.80000000000000004
		-0.80000000000000004 0 0
		0 0 0.80000000000000004
		0 0.80000000000000004 0
		0 0 -0.80000000000000004
		0 -0.80000000000000004 0
		0 0 0.80000000000000004
		;
createNode transform -n "LegSolvers" -p "Mare_Rig";
	rename -uid "3795CD38-41FE-3D7E-D147-569EF3A471F0";
	setAttr ".v" no;
createNode ikHandle -n "LFront_IKHandle" -p "LegSolvers";
	rename -uid "B378F8FB-412E-06C4-65CD-6EB4F5E221E5";
	setAttr ".roc" yes;
createNode pointConstraint -n "LFront_IKHandle_pointConstraint1" -p "LFront_IKHandle";
	rename -uid "FAA30F8D-4F8C-AA25-8595-DEAEB03D0A71";
	addAttr -dcb 0 -ci true -k true -sn "w0" -ln "LFrontIK_CTRLW0" -dv 1 -min 0 -at "double";
	setAttr -k on ".nds";
	setAttr -k off ".v";
	setAttr -k off ".tx";
	setAttr -k off ".ty";
	setAttr -k off ".tz";
	setAttr -k off ".rx";
	setAttr -k off ".ry";
	setAttr -k off ".rz";
	setAttr -k off ".sx";
	setAttr -k off ".sy";
	setAttr -k off ".sz";
	setAttr ".erp" yes;
	setAttr ".rst" -type "double3" -2.5 3 -5.5 ;
	setAttr -k on ".w0";
createNode poleVectorConstraint -n "LFront_IKHandle_poleVectorConstraint1" -p "LFront_IKHandle";
	rename -uid "DC995DED-48EC-5A1A-B5E3-74BE5BE878F5";
	addAttr -dcb 0 -ci true -k true -sn "w0" -ln "LFrontPole_CTRLW0" -dv 1 -min 0 -at "double";
	setAttr -k on ".nds";
	setAttr -k off ".v";
	setAttr -k off ".tx";
	setAttr -k off ".ty";
	setAttr -k off ".tz";
	setAttr -k off ".rx";
	setAttr -k off ".ry";
	setAttr -k off ".rz";
	setAttr -k off ".sx";
	setAttr -k off ".sy";
	setAttr -k off ".sz";
	setAttr ".erp" yes;
	setAttr ".rst" -type "double3" 3.424497699513477 -6.1194249567515708 8.4376656115149604 ;
	setAttr -k on ".w0";
createNode ikHandle -n "LHind_IKHandle" -p "LegSolvers";
	rename -uid "93338A7F-42B7-F04D-39F5-E1A9304CD009";
	setAttr ".roc" yes;
createNode pointConstraint -n "LHind_IKHandle_pointConstraint1" -p "LHind_IKHandle";
	rename -uid "D86F9931-4CB3-4CC4-415C-25A42675B16B";
	addAttr -dcb 0 -ci true -k true -sn "w0" -ln "LHindIK_CTRLW0" -dv 1 -min 0 -at "double";
	setAttr -k on ".nds";
	setAttr -k off ".v";
	setAttr -k off ".tx";
	setAttr -k off ".ty";
	setAttr -k off ".tz";
	setAttr -k off ".rx";
	setAttr -k off ".ry";
	setAttr -k off ".rz";
	setAttr -k off ".sx";
	setAttr -k off ".sy";
	setAttr -k off ".sz";
	setAttr ".erp" yes;
	setAttr ".rst" -type "double3" -3 2 8 ;
	setAttr -k on ".w0";
createNode poleVectorConstraint -n "LHind_IKHandle_poleVectorConstraint1" -p "LHind_IKHandle";
	rename -uid "AAEF86B1-4192-16CE-B5E3-65845148035A";
	addAttr -dcb 0 -ci true -k true -sn "w0" -ln "LHindPole_CTRLW0" -dv 1 -min 0 -at "double";
	setAttr -k on ".nds";
	setAttr -k off ".v";
	setAttr -k off ".tx";
	setAttr -k off ".ty";
	setAttr -k off ".tz";
	setAttr -k off ".rx";
	setAttr -k off ".ry";
	setAttr -k off ".rz";
	setAttr -k off ".sx";
	setAttr -k off ".sy";
	setAttr -k off ".sz";
	setAttr ".erp" yes;
	setAttr ".rst" -type "double3" 0 -1.3900310562001472 9.8548291908991672 ;
	setAttr -k on ".w0";
createNode ikHandle -n "RFront_IKHandle" -p "LegSolvers";
	rename -uid "E2420E34-48A7-8802-6852-8EBEDE0A665F";
	setAttr ".roc" yes;
createNode pointConstraint -n "RFront_IKHandle_pointConstraint1" -p "RFront_IKHandle";
	rename -uid "DBF72A14-4F12-3173-CCF9-E88D91A2505D";
	addAttr -dcb 0 -ci true -k true -sn "w0" -ln "RFrontIK_CTRLW0" -dv 1 -min 0 -at "double";
	setAttr -k on ".nds";
	setAttr -k off ".v";
	setAttr -k off ".tx";
	setAttr -k off ".ty";
	setAttr -k off ".tz";
	setAttr -k off ".rx";
	setAttr -k off ".ry";
	setAttr -k off ".rz";
	setAttr -k off ".sx";
	setAttr -k off ".sy";
	setAttr -k off ".sz";
	setAttr ".erp" yes;
	setAttr ".rst" -type "double3" 2.5 3 -5.5 ;
	setAttr -k on ".w0";
createNode poleVectorConstraint -n "RFront_IKHandle_poleVectorConstraint1" -p "RFront_IKHandle";
	rename -uid "B4DD624B-4087-0B49-A0B3-0DA2C472BDFA";
	addAttr -dcb 0 -ci true -k true -sn "w0" -ln "RFrontPole_CTRLW0" -dv 1 -min 0 -at "double";
	setAttr -k on ".nds";
	setAttr -k off ".v";
	setAttr -k off ".tx";
	setAttr -k off ".ty";
	setAttr -k off ".tz";
	setAttr -k off ".rx";
	setAttr -k off ".ry";
	setAttr -k off ".rz";
	setAttr -k off ".sx";
	setAttr -k off ".sy";
	setAttr -k off ".sz";
	setAttr ".erp" yes;
	setAttr ".rst" -type "double3" -3.424497699513477 -6.1194249567515708 8.4376656115149604 ;
	setAttr -k on ".w0";
createNode ikHandle -n "RHind_IKHandle" -p "LegSolvers";
	rename -uid "930FBBDE-422F-25E5-FF2E-64B32F60DA67";
	setAttr ".roc" yes;
createNode pointConstraint -n "RHind_IKHandle_pointConstraint1" -p "RHind_IKHandle";
	rename -uid "5E02C4B0-471A-9358-A2A4-E39716ADAD0A";
	addAttr -dcb 0 -ci true -k true -sn "w0" -ln "RHindIK_CTRLW0" -dv 1 -min 0 -at "double";
	setAttr -k on ".nds";
	setAttr -k off ".v";
	setAttr -k off ".tx";
	setAttr -k off ".ty";
	setAttr -k off ".tz";
	setAttr -k off ".rx";
	setAttr -k off ".ry";
	setAttr -k off ".rz";
	setAttr -k off ".sx";
	setAttr -k off ".sy";
	setAttr -k off ".sz";
	setAttr ".erp" yes;
	setAttr ".rst" -type "double3" 3 2 8 ;
	setAttr -k on ".w0";
createNode poleVectorConstraint -n "RHind_IKHandle_poleVectorConstraint1" -p "RHind_IKHandle";
	rename -uid "AD0B1EAD-4278-594A-94C5-79A1DC21AC7D";
	addAttr -dcb 0 -ci true -k true -sn "w0" -ln "RHindPole_CTRLW0" -dv 1 -min 0 -at "double";
	setAttr -k on ".nds";
	setAttr -k off ".v";
	setAttr -k off ".tx";
	setAttr -k off ".ty";
	setAttr -k off ".tz";
	setAttr -k off ".rx";
	setAttr -k off ".ry";
	setAttr -k off ".rz";
	setAttr -k off ".sx";
	setAttr -k off ".sy";
	setAttr -k off ".sz";
	setAttr ".erp" yes;
	setAttr ".rst" -type "double3" 0 -1.0054100676992768 10.276195702123138 ;
	setAttr -k on ".w0";
createNode lightLinker -s -n "lightLinker1";
	rename -uid "7802A486-43E2-AE8A-D771-ACBFD3773FB1";
	setAttr -s 4 ".lnk";
	setAttr -s 4 ".slnk";
createNode displayLayerManager -n "layerManager";
	rename -uid "70C06B30-4E96-78F6-5266-95AC436191A3";
createNode displayLayer -n "defaultLayer";
	rename -uid "F240F6AC-4881-E869-2BA7-7FB80B28F151";
	setAttr ".ufem" -type "stringArray" 0  ;
createNode renderLayerManager -n "renderLayerManager";
	rename -uid "A5E35E92-420C-5196-F07A-C3BA8320D3C1";
createNode renderLayer -n "defaultRenderLayer";
	rename -uid "FE51207F-427F-F7C0-9476-0AA51C7D8414";
	setAttr ".g" yes;
createNode shadingEngine -n "MareBodySG";
	rename -uid "22032F2F-4815-F267-280F-A399E433C896";
	setAttr ".ihi" 0;
	setAttr -s 72 ".dsm";
	setAttr ".ro" yes;
createNode materialInfo -n "materialInfo1";
	rename -uid "EDFB714E-4E6F-9C92-F904-6D92D3A009A5";
createNode lambert -n "MareBody_MAT";
	rename -uid "A7B92C30-4099-384C-21E0-FE94FFECC26C";
createNode file -n "MareBody_PNG";
	rename -uid "84883F9C-45B6-D9BD-5892-82889EAD5E7A";
	setAttr ".ftn" -type "string" "../Textures/BaseTexture.png";
	setAttr ".ft" 0;
	setAttr ".cs" -type "string" "sRGB";
createNode plusMinusAverage -n "Root_RestPosition";
	rename -uid "3C901D1F-464A-FA64-1D06-6C8690D0E05B";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 2 0 0 0;
createNode plusMinusAverage -n "Body_RestPosition";
	rename -uid "B28B33ED-49F2-7B0A-75E0-AFB0DDF21D8E";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 14 -2 0 0 0;
createNode plusMinusAverage -n "BodyAccessory_RestPosition";
	rename -uid "575A8841-4E26-E761-5EA0-E3971D79828C";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "Back_RestPosition";
	rename -uid "8081FFD2-4F3C-9927-F4F3-FA81597C0B12";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "Wings_RestPosition";
	rename -uid "ADF285EC-4623-0AA5-D957-56A2D6444E56";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 2 0 0 0 0;
createNode plusMinusAverage -n "Opend_RestPosition";
	rename -uid "5B3AAF86-485C-8D52-1218-51952778790C";
	setAttr -s 2 ".i3[0:1]" -type "float3"  4 1 1 0 0 0;
createNode plusMinusAverage -n "ROpendWing_RestPosition";
	rename -uid "A934C10F-416B-5B47-F00E-819E1EC784D3";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "ROpendWing01_RestPosition";
	rename -uid "E45DE20F-4CBC-9C31-FAE5-ED986B31B47B";
	setAttr -s 2 ".i3[0:1]" -type "float3"  6 0 0 0 0 0;
createNode plusMinusAverage -n "LOpendWing_RestPosition";
	rename -uid "0374E83E-42F6-9A5C-B63C-6D8E8243CCE9";
	setAttr -s 2 ".i3[0:1]" -type "float3"  -8 0 0 0 0 0;
createNode plusMinusAverage -n "LOpendWing01_RestPosition";
	rename -uid "6F6CB0EC-4D99-EA88-8BFA-02B4380594CD";
	setAttr -s 2 ".i3[0:1]" -type "float3"  -5 0 0 0 0 0;
createNode plusMinusAverage -n "Closed_RestPosition";
	rename -uid "563446C5-4729-B852-E222-46B78D9BD0A5";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "LClosedWing_RestPosition";
	rename -uid "ADCBBCAA-4CBD-CB90-6927-8B9322E94D98";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "RClosedWing_RestPosition";
	rename -uid "05F3D310-4E1E-8165-CF22-80B6B381A174";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "BodyParts_RestPosition";
	rename -uid "EEF25973-4898-9857-8374-0DA2B72CBD10";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "Legs_RestPosition";
	rename -uid "F5AA61F2-4D8C-0EF2-1BC3-22B9CB6E9EE3";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 -14 0 0 0 0;
createNode plusMinusAverage -n "ForeLegs_RestPosition";
	rename -uid "B078484B-4FC0-283D-5FFA-87B01E212BFE";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "LForeLeg_RestPosition";
	rename -uid "DD9DD287-406C-08F0-7614-CE90D39A1116";
	setAttr -s 2 ".i3[0:1]" -type "float3"  -3 13 -4 0 0 0;
createNode plusMinusAverage -n "LFrontCalf_RestPosition";
	rename -uid "F559A513-486D-1747-05E5-DE9C58CA332E";
	setAttr -s 3 ".i3[0:2]" -type "float3"  0.5 -5 0 0 0 0 0 0 0;
	setAttr -s 2 ".i3";
createNode plusMinusAverage -n "LFrontHoof_RestPosition";
	rename -uid "37F4197D-4383-F1CD-DCDB-A69B7F2683D2";
	setAttr -s 3 ".i3[0:2]" -type "float3"  0 -5 -1.5 0 0 0 0 0 0;
	setAttr -s 2 ".i3";
createNode plusMinusAverage -n "LFrontHoofLocator_RestPosition";
	rename -uid "71449844-49E3-C047-3522-0C9D8AD939F8";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 3 0 0 0;
createNode plusMinusAverage -n "RForeLeg_RestPosition";
	rename -uid "2697E8F6-4611-465D-3459-5D8F4358C4FE";
	setAttr -s 2 ".i3[0:1]" -type "float3"  3 13 -4 0 0 0;
createNode plusMinusAverage -n "RFrontCalf_RestPosition";
	rename -uid "A4D425AF-4776-0BA3-F4FF-A2923ACCEC90";
	setAttr -s 3 ".i3[0:2]" -type "float3"  -0.5 -5 0 0 0 0 0 0 0;
	setAttr -s 2 ".i3";
createNode plusMinusAverage -n "RFrontHoof_RestPosition";
	rename -uid "99014C9A-4B6F-4C79-E5B3-28AC53BFD84F";
	setAttr -s 3 ".i3[0:2]" -type "float3"  0 -5 -1.5 0 0 0 0 0 0;
	setAttr -s 2 ".i3";
createNode plusMinusAverage -n "RFrontHoofLocator_RestPosition";
	rename -uid "0095F765-4D3A-1521-13B5-9B90C3C81F7E";
	setAttr -s 2 ".i3[0:1]" -type "float3"  -0.020950001 0.035250001
		 2.82221007 0 0 0;
createNode plusMinusAverage -n "HindLegs_RestPosition";
	rename -uid "4F94BA4F-46AF-BD8B-B35F-B9A3D43ECCAF";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "RHindLeg_RestPosition";
	rename -uid "C1057234-4A15-EBA0-9A3E-B5A24EFD8060";
	setAttr -s 2 ".i3[0:1]" -type "float3"  3 13 5.5 0 0 0;
createNode plusMinusAverage -n "RHindCalf_RestPosition";
	rename -uid "9B578AD1-4BBE-8820-7B38-009A45DD5BFE";
	setAttr -s 3 ".i3[0:2]" -type "float3"  0 -3 1.5 0 0 0 0 0 0;
	setAttr -s 2 ".i3";
createNode plusMinusAverage -n "RHindHoof_RestPosition";
	rename -uid "63D2BE8F-48D2-2FC8-F980-BC9756A9EE07";
	setAttr -s 3 ".i3[0:2]" -type "float3"  0 -8 1 0 0 0 0 0 0;
	setAttr -s 2 ".i3";
createNode plusMinusAverage -n "LHindLeg_RestPosition";
	rename -uid "9ADD2E12-4951-DA52-33F9-E5934B05FC90";
	setAttr -s 2 ".i3[0:1]" -type "float3"  -3 13 6 0 0 0;
createNode plusMinusAverage -n "LHindCalf_RestPosition";
	rename -uid "AC3F6F0F-4D17-43C6-04BF-DCAC552826A8";
	setAttr -s 3 ".i3[0:2]" -type "float3"  0 -3 1 0 0 0 0 0 0;
	setAttr -s 2 ".i3";
createNode plusMinusAverage -n "LHindHoof_RestPosition";
	rename -uid "E3017609-4402-6815-8F69-09810184B349";
	setAttr -s 3 ".i3[0:2]" -type "float3"  0 -8 1 0 0 0 0 0 0;
	setAttr -s 2 ".i3";
createNode plusMinusAverage -n "Neck_RestPosition";
	rename -uid "276DF5B0-4A99-7DBF-841E-B99E30B2DC92";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 3 -2 0 0 0;
createNode plusMinusAverage -n "Head_RestPosition";
	rename -uid "62A07DF2-46EF-304E-898A-58894C7CA150";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 4 -1 0 0 0;
createNode plusMinusAverage -n "Accessories_RestPosition";
	rename -uid "B88F68D9-4E81-E871-0E20-279B208B64D3";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 7 -7.19999981 0 0 0;
createNode plusMinusAverage -n "Top_RestPosition";
	rename -uid "0634DBF4-404C-F751-7FAF-F7B7981F47B2";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "Horn_RestPosition";
	rename -uid "5F6A9731-4B67-F176-67B8-DF95EDA527D3";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "Ears_RestPosition";
	rename -uid "3501529E-4483-3F68-7927-82ADC3B39727";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 -7 7.19999981 0 0 0;
createNode plusMinusAverage -n "LeftEar_RestPosition";
	rename -uid "B1AB8849-45A7-7C5A-92EF-C38D64430570";
	setAttr -s 2 ".i3[0:1]" -type "float3"  -4 8 1 0 0 0;
createNode plusMinusAverage -n "RightEar_RestPosition";
	rename -uid "217AEA0E-4956-30E1-2E8A-8BA423EADA96";
	setAttr -s 2 ".i3[0:1]" -type "float3"  4 8 1 0 0 0;
createNode plusMinusAverage -n "Front_RestPosition";
	rename -uid "AF050BAB-45B7-7B60-E203-D0BF9108F601";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0.40000001 -4.125 1.049999952
		 0 0 0;
createNode plusMinusAverage -n "Nose_RestPosition";
	rename -uid "2E183043-4E03-DC66-27B7-41893F6A5A80";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "Face_RestPosition";
	rename -uid "2A83EE1D-419F-5437-E50F-FDA5F6BD1261";
	setAttr -s 2 ".i3[0:1]" -type "float3"  -0.40000001 -2.875 6.1500001
		 0 0 0;
createNode plusMinusAverage -n "Emotions_RestPosition";
	rename -uid "07B53CE0-4D67-46AF-B4FE-8BBB6C0231F6";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "emot_RestPosition";
	rename -uid "7C2FC190-41B4-7BCD-2C21-A9A5ACE79E39";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "Common_RestPosition";
	rename -uid "192D6F9F-4383-74BF-6A98-34A5C7EEB376";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "CommonFace_RestPosition";
	rename -uid "BD227535-40C4-1351-CBDA-CC81D9B7D189";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "leye_RestPosition";
	rename -uid "E9CFDCD6-4CC9-3A15-E2CA-5BAF6274F3A6";
	setAttr -s 2 ".i3[0:1]" -type "float3"  -1.5 4.4000001 -6.5999999
		 0 0 0;
createNode plusMinusAverage -n "reye_RestPosition";
	rename -uid "6B865D8A-4680-C829-4BB9-A2B20D7498C1";
	setAttr -s 2 ".i3[0:1]" -type "float3"  1.29999995 4.5999999 -6.5
		 0 0 0;
createNode reverse -n "OpenWingSwitch";
	rename -uid "2EF0727F-496F-F6F6-4DB0-C1B57DD24CDC";
createNode ikRPsolver -n "ikRPsolver";
	rename -uid "3BA10931-4DCD-9AB3-D6A9-F1A7F64E7AA4";
createNode pairBlend -n "LForeLeg_IKFK";
	rename -uid "6774535E-49D3-46C5-D647-4B849D53386F";
	setAttr ".ri" 1;
createNode pairBlend -n "LFrontCalf_IKFK";
	rename -uid "498973CE-43E8-6C0F-49B4-F992312F9C10";
	setAttr ".ri" 1;
createNode pairBlend -n "LFrontHoof_IKFK";
	rename -uid "89C07A05-465E-4EF6-37B9-FBBE6A209126";
	setAttr ".ri" 1;
createNode pairBlend -n "LHindLeg_IKFK";
	rename -uid "E631E851-496C-AECD-4228-D59537F714BF";
	setAttr ".ri" 1;
createNode pairBlend -n "LHindCalf_IKFK";
	rename -uid "5764CC2C-4A41-41D4-88D0-26BB305531D1";
	setAttr ".ri" 1;
createNode pairBlend -n "LHindHoof_IKFK";
	rename -uid "F662865C-47A7-97AB-D726-29AB8BCE9326";
	setAttr ".ri" 1;
createNode pairBlend -n "RForeLeg_IKFK";
	rename -uid "550BB510-4C15-B9B5-BD8B-B791AEF097E8";
	setAttr ".ri" 1;
createNode pairBlend -n "RFrontCalf_IKFK";
	rename -uid "0026178A-483B-8EA5-B77A-25935838DF45";
	setAttr ".ri" 1;
createNode pairBlend -n "RFrontHoof_IKFK";
	rename -uid "C6644774-454E-6319-C636-489CADF518E7";
	setAttr ".ri" 1;
createNode pairBlend -n "RHindLeg_IKFK";
	rename -uid "F98482EE-4AA3-26AC-4DF7-D4A8C7D7350D";
	setAttr ".ri" 1;
createNode pairBlend -n "RHindCalf_IKFK";
	rename -uid "5C5EC46A-455D-357B-FC5B-7489A6E826BB";
	setAttr ".ri" 1;
createNode pairBlend -n "RHindHoof_IKFK";
	rename -uid "374CEAD8-4075-0689-A849-CE93DBBA969B";
	setAttr ".ri" 1;
createNode objectSet -n "Mare_Animation_Controls";
	rename -uid "260EF001-4667-2DF7-6485-A896599076AF";
	setAttr ".ihi" 0;
	setAttr -s 41 ".dsm";
createNode script -n "uiConfigurationScriptNode";
	rename -uid "741F42BF-427C-7E6C-4868-C2AB0F912D11";
	setAttr ".b" -type "string" "// Maya Mel UI Configuration File.\n// No UI generated in batch mode.\n";
	setAttr ".st" 3;
createNode script -n "sceneConfigurationScriptNode";
	rename -uid "C0054716-4B24-44B9-0C29-F2A443644032";
	setAttr ".b" -type "string" "playbackOptions -min 1 -max 100 -ast 1 -aet 100 ";
	setAttr ".st" 6;
createNode shadingEngine -n "MareHairSG";
	rename -uid "4C5A9CCD-4581-BAB4-0057-ADB465755EEA";
	setAttr ".ihi" 0;
	setAttr -s 27 ".dsm";
	setAttr ".ro" yes;
createNode materialInfo -n "materialInfo2";
	rename -uid "4CC1FD6B-41EF-DF57-7037-248AFBED69BD";
createNode lambert -n "MareHair_MAT";
	rename -uid "00F5BC26-42B3-4293-A8E6-1190D0E1C786";
createNode file -n "MareHair_PNG";
	rename -uid "47496700-415D-3756-48DC-419AA48A5C19";
	setAttr ".ftn" -type "string" "../Textures/Mane/style_09.png";
	setAttr ".ft" 0;
	setAttr ".cs" -type "string" "sRGB";
createNode plusMinusAverage -n "Butt_RestPosition";
	rename -uid "16F029CB-4117-47BB-6E91-9687818E2E01";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 -14 8 0 0 0;
createNode plusMinusAverage -n "Tail_RestPosition";
	rename -uid "F2E21495-40A1-9BA9-D1DE-12B31F7A1230";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 16 0 0 0 0;
createNode plusMinusAverage -n "Mane_RestPosition";
	rename -uid "A7EDAD91-4C1C-9D6F-5534-7F832023FDB3";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 -7 7.19999981 0 0 0;
createNode plusMinusAverage -n "FrontMane_RestPosition";
	rename -uid "2CF57061-4265-080A-B68D-76BB56C90C58";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "BackMane_RestPosition";
	rename -uid "CC3D088E-49DC-CB6A-8047-6F8579E1E588";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "Smeile_RestPosition";
	rename -uid "A9CF8E41-435F-8D91-B25B-3B88FD203171";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode plusMinusAverage -n "close_RestPosition";
	rename -uid "A33AE702-4475-5896-1C1E-E688D6A19B67";
	setAttr -s 2 ".i3[0:1]" -type "float3"  0 0 0 0 0 0;
createNode condition -n "CommonFace_faceSwitch";
	rename -uid "FCE95F38-43BE-338D-7F42-60B9CD24DC74";
	setAttr ".ct" -type "float3" 1 0 0 ;
	setAttr ".cf" -type "float3" 0 1 1 ;
createNode condition -n "close_faceSwitch";
	rename -uid "36A51FC1-4BE1-1EC1-FF6F-CABFD7E915EE";
	setAttr ".st" 1;
	setAttr ".ct" -type "float3" 1 0 0 ;
	setAttr ".cf" -type "float3" 0 1 1 ;
createNode condition -n "Smeile_faceSwitch";
	rename -uid "44E36D36-4BC0-8764-2D19-34AF60D814B4";
	setAttr ".st" 2;
	setAttr ".ct" -type "float3" 1 0 0 ;
	setAttr ".cf" -type "float3" 0 1 1 ;
createNode multMatrix -n "ForeLegs_localSpace";
	rename -uid "437D4CD1-48D3-1D1B-1648-5E8C0EA93706";
	setAttr -s 4 ".i";
createNode decomposeMatrix -n "ForeLegs_localPose";
	rename -uid "F8B89B95-4367-3221-5CB7-9C8DCB4A11BC";
createNode multMatrix -n "HindLegs_localSpace";
	rename -uid "C65D5AE2-41B1-E29E-8D08-0092F3187A9C";
	setAttr -s 4 ".i";
createNode decomposeMatrix -n "HindLegs_localPose";
	rename -uid "2D1E5409-46FF-A01C-D393-5792AB3CE99D";
createNode multMatrix -n "Neck_inActorSpace";
	rename -uid "FB8E8486-4111-BEE9-F6C0-87B6B752406E";
	setAttr -s 2 ".i";
createNode decomposeMatrix -n "Head_spaceRotation";
	rename -uid "843AF531-4934-9A50-9B30-A8822B1A0274";
createNode pairBlend -n "Head_spaceBlend";
	rename -uid "6D83EBA0-4173-0F23-26FB-849A50E60C14";
	setAttr ".ri" 1;
createNode multMatrix -n "Head_localSpace";
	rename -uid "C90C7E49-4CD4-EDE3-EF17-D1AD57F8FF18";
	setAttr -s 2 ".i";
createNode decomposeMatrix -n "Head_localPose";
	rename -uid "E925196C-4FCA-7473-4AEF-D490D7C9E7A5";
createNode composeMatrix -n "LFrontHoof_angle";
	rename -uid "75699A9B-490E-1B8B-4647-88B9B5198718";
createNode vectorProduct -n "LFrontHoof_normal";
	rename -uid "2230145B-4074-D9B2-E435-808F83935E6C";
	setAttr ".op" 3;
	setAttr ".i1" -type "float3" 0 1 0 ;
createNode plusMinusAverage -n "LFrontHoof_lowestCorner";
	rename -uid "488264E0-44CF-B6B9-698C-30AA66A9BFBC";
	setAttr -s 5 ".i1[4]"  -0.23;
	setAttr -s 4 ".i1";
createNode multiplyDivide -n "LFrontHoof_rangeX";
	rename -uid "21529898-4761-93A0-7519-EBBEAA89ED98";
	setAttr ".i2" -type "float3" -2 2 1 ;
createNode condition -n "LFrontHoof_minX";
	rename -uid "F7FEA041-48E8-18E0-1448-8F855F377535";
	setAttr ".op" 4;
createNode multiplyDivide -n "LFrontHoof_rangeY";
	rename -uid "A8B20584-43EF-79B3-AB3B-7B9E04326F32";
	setAttr ".i2" -type "float3" -1 5 1 ;
createNode condition -n "LFrontHoof_minY";
	rename -uid "C521E9C0-4E8C-3D53-6C3D-0F8402771C85";
	setAttr ".op" 4;
createNode multiplyDivide -n "LFrontHoof_rangeZ";
	rename -uid "43B38F12-43DC-4DBF-0B55-00A629C97F1B";
	setAttr ".i2" -type "float3" 0 4 1 ;
createNode condition -n "LFrontHoof_minZ";
	rename -uid "B35D1528-4F39-8874-A0B6-88B4A706123C";
	setAttr ".op" 4;
createNode multDoubleLinear -n "LFrontHoof_soleLevel";
	rename -uid "F0BAA0A1-4355-A30C-ADFA-7BB6A45F6B82";
	setAttr ".i2" 3;
createNode clamp -n "LFrontHoof_depth";
	rename -uid "BF0D6721-457E-E933-349C-61B18EAFDA81";
	setAttr ".mn" -type "float3" -3.25 0 0 ;
createNode multDoubleLinear -n "LFrontHoof_amount";
	rename -uid "AAEAF417-4B11-72BD-974F-A4BD6CFBA324";
createNode multiplyDivide -n "LFrontHoof_seam";
	rename -uid "948D5764-4F2C-ACCE-DCC7-BDBE46938A3F";
createNode composeMatrix -n "LFrontCalf_frame";
	rename -uid "8788829B-4A60-C70D-7132-0B950E5817C2";
createNode vectorProduct -n "LFrontCalf_return";
	rename -uid "D9B62EE3-4FB9-7D24-AED1-268D305CA8CC";
	setAttr ".op" 3;
createNode multiplyDivide -n "LFrontCalf_ikPin";
	rename -uid "136A447A-46F7-6E57-9023-BCBD38C46767";
createNode multDoubleLinear -n "LFrontCalf_invert";
	rename -uid "C7C6CE1E-4863-8AAD-E58A-ECB2F1F69B90";
	setAttr ".i2" -1;
createNode composeMatrix -n "LHindHoof_angle";
	rename -uid "FDEE59C6-4D62-29DF-596C-82940263BD41";
createNode vectorProduct -n "LHindHoof_normal";
	rename -uid "575568C1-4691-1EEC-7C14-DA8C18FD09D2";
	setAttr ".op" 3;
	setAttr ".i1" -type "float3" 0 1 0 ;
createNode plusMinusAverage -n "LHindHoof_lowestCorner";
	rename -uid "90D01E7F-413A-16A9-37F3-BCBE3ED06CA2";
	setAttr -s 5 ".i1[4]"  -0.23;
	setAttr -s 4 ".i1";
createNode multiplyDivide -n "LHindHoof_rangeX";
	rename -uid "BAE60BFB-42E2-CA54-72D7-C7AB4EF6FB7C";
	setAttr ".i2" -type "float3" -1.9 2.0999999 1 ;
createNode condition -n "LHindHoof_minX";
	rename -uid "2C62F3A7-4632-8459-D8A2-5ABFF6AD2A85";
	setAttr ".op" 4;
createNode multiplyDivide -n "LHindHoof_rangeY";
	rename -uid "494DA435-4D38-7E41-6CD8-2DA8A5B802FE";
	setAttr ".i2" -type "float3" -1 8 1 ;
createNode condition -n "LHindHoof_minY";
	rename -uid "53A81E1D-44FE-01AB-FFE0-B6AAFDA58640";
	setAttr ".op" 4;
createNode multiplyDivide -n "LHindHoof_rangeZ";
	rename -uid "A916ABC7-4986-8935-CAE1-C4973ECBD7B3";
	setAttr ".i2" -type "float3" -2.5 1.5 1 ;
createNode condition -n "LHindHoof_minZ";
	rename -uid "0A5F6C2D-4174-E051-4641-CFA4E3F90E67";
	setAttr ".op" 4;
createNode multDoubleLinear -n "LHindHoof_soleLevel";
	rename -uid "7801294B-4996-4A6B-995A-8B86DED63378";
	setAttr ".i2" 2;
createNode clamp -n "LHindHoof_depth";
	rename -uid "CD8B2451-4B2D-5000-4C0D-CC9415149184";
	setAttr ".mn" -type "float3" -3.25 0 0 ;
createNode multDoubleLinear -n "LHindHoof_amount";
	rename -uid "731573B2-4774-4E32-7B46-79AD938D3156";
createNode multiplyDivide -n "LHindHoof_seam";
	rename -uid "7DFB2EC0-46F5-677F-31C0-2696A69C9ACC";
createNode composeMatrix -n "LHindCalf_frame";
	rename -uid "D57C2BA9-4439-0B3A-A471-DE8CD53CFD00";
createNode vectorProduct -n "LHindCalf_return";
	rename -uid "A57665F3-4837-A368-6168-E8AEFA4CAF95";
	setAttr ".op" 3;
createNode multiplyDivide -n "LHindCalf_ikPin";
	rename -uid "9B2EEA2A-4126-B00D-738D-1383901E2CF9";
createNode multDoubleLinear -n "LHindCalf_invert";
	rename -uid "B6CF192D-4564-62D8-1D10-65814CDF14AE";
	setAttr ".i2" -1;
createNode composeMatrix -n "RFrontHoof_angle";
	rename -uid "2E728E8A-422D-1E0F-54A6-45BEEB4F4227";
createNode vectorProduct -n "RFrontHoof_normal";
	rename -uid "53E40C68-4739-BC5E-9242-12857DB585B4";
	setAttr ".op" 3;
	setAttr ".i1" -type "float3" 0 1 0 ;
createNode plusMinusAverage -n "RFrontHoof_lowestCorner";
	rename -uid "EB39F8E9-4016-6419-F5BA-CA8461D97BD6";
	setAttr -s 5 ".i1[4]"  -0.23;
	setAttr -s 4 ".i1";
createNode multiplyDivide -n "RFrontHoof_rangeX";
	rename -uid "FE48810E-424B-1556-114C-E18B8E79EE04";
	setAttr ".i2" -type "float3" -2 2 1 ;
createNode condition -n "RFrontHoof_minX";
	rename -uid "99993D2B-44F4-4632-68AF-47B85493D1C3";
	setAttr ".op" 4;
createNode multiplyDivide -n "RFrontHoof_rangeY";
	rename -uid "18B64684-4397-214B-7CCC-E08BA2A459C0";
	setAttr ".i2" -type "float3" -1 5 1 ;
createNode condition -n "RFrontHoof_minY";
	rename -uid "D8412E77-4FB8-FC39-13CD-08AD532CF01F";
	setAttr ".op" 4;
createNode multiplyDivide -n "RFrontHoof_rangeZ";
	rename -uid "B60B69A6-4390-E2A2-4A91-CBBBC98B551E";
	setAttr ".i2" -type "float3" 0 4 1 ;
createNode condition -n "RFrontHoof_minZ";
	rename -uid "B2B92CF4-4DE2-3507-CF45-2D9FDB8C6C32";
	setAttr ".op" 4;
createNode multDoubleLinear -n "RFrontHoof_soleLevel";
	rename -uid "EBEB80C4-4E3C-BF80-BEF6-E3AC7B549FEC";
	setAttr ".i2" 3;
createNode clamp -n "RFrontHoof_depth";
	rename -uid "3FE9FDED-43E5-17E6-B77F-7498BCEF0FB3";
	setAttr ".mn" -type "float3" -3.25 0 0 ;
createNode multDoubleLinear -n "RFrontHoof_amount";
	rename -uid "36073E4B-4016-D1CB-4D45-0FA4B0B40701";
createNode multiplyDivide -n "RFrontHoof_seam";
	rename -uid "B88D4EE3-4330-B94C-8E0E-3CA3B10B1184";
createNode composeMatrix -n "RFrontCalf_frame";
	rename -uid "6629142F-41C2-7D10-5EC3-0C806C4DB5C5";
createNode vectorProduct -n "RFrontCalf_return";
	rename -uid "F647D4E4-488C-1EFA-EC50-59963E8082B8";
	setAttr ".op" 3;
createNode multiplyDivide -n "RFrontCalf_ikPin";
	rename -uid "29E1650C-4587-C748-7691-71AEC916FA35";
createNode multDoubleLinear -n "RFrontCalf_invert";
	rename -uid "8477D337-4D1F-9505-E018-40902EA86621";
	setAttr ".i2" -1;
createNode composeMatrix -n "RHindHoof_angle";
	rename -uid "D93B3B80-42F7-0272-F5FC-348944822224";
createNode vectorProduct -n "RHindHoof_normal";
	rename -uid "7A78F782-4ECB-D0F6-AF60-EF868718759B";
	setAttr ".op" 3;
	setAttr ".i1" -type "float3" 0 1 0 ;
createNode plusMinusAverage -n "RHindHoof_lowestCorner";
	rename -uid "0F3ECF6C-46E7-2321-192E-DCA63CA42F97";
	setAttr -s 5 ".i1[4]"  -0.23;
	setAttr -s 4 ".i1";
createNode multiplyDivide -n "RHindHoof_rangeX";
	rename -uid "D57CB332-457C-927D-2409-28B893DEDDE3";
	setAttr ".i2" -type "float3" -2.0999999 1.9 1 ;
createNode condition -n "RHindHoof_minX";
	rename -uid "D736003B-4765-D5E1-2236-AEB149B883FE";
	setAttr ".op" 4;
createNode multiplyDivide -n "RHindHoof_rangeY";
	rename -uid "011D34D0-4EDD-9F66-F468-C3A4E0E0B326";
	setAttr ".i2" -type "float3" -1 8 1 ;
createNode condition -n "RHindHoof_minY";
	rename -uid "172BEFDD-4645-1FC0-F232-ECB018EA7843";
	setAttr ".op" 4;
createNode multiplyDivide -n "RHindHoof_rangeZ";
	rename -uid "2CBBA6F1-4EEB-F48C-D142-8A98D02BFA64";
	setAttr ".i2" -type "float3" -2.5 1.5 1 ;
createNode condition -n "RHindHoof_minZ";
	rename -uid "968D5809-43BD-DEC9-A3BD-4CA10C98FAE7";
	setAttr ".op" 4;
createNode multDoubleLinear -n "RHindHoof_soleLevel";
	rename -uid "52EAB076-426A-E997-FC46-AFA38E5EF834";
	setAttr ".i2" 2;
createNode clamp -n "RHindHoof_depth";
	rename -uid "DD7E9550-40C7-2746-6CD8-7F8BCE221ED8";
	setAttr ".mn" -type "float3" -3.25 0 0 ;
createNode multDoubleLinear -n "RHindHoof_amount";
	rename -uid "3A145C17-40B5-E77B-D1FE-AEA120AAA58B";
createNode multiplyDivide -n "RHindHoof_seam";
	rename -uid "46588F96-4910-8299-BF8A-BFA2A09C2BA1";
createNode composeMatrix -n "RHindCalf_frame";
	rename -uid "ED31B78B-4045-8BA8-2653-0CA9EDBBD8D7";
createNode vectorProduct -n "RHindCalf_return";
	rename -uid "9E9F2025-4F4E-9759-39FC-308346D03025";
	setAttr ".op" 3;
createNode multiplyDivide -n "RHindCalf_ikPin";
	rename -uid "C633E53C-40EB-D75A-A9EE-9A8BADA5042E";
createNode multDoubleLinear -n "RHindCalf_invert";
	rename -uid "CD851988-41F2-BD6B-950E-4DBB5149E607";
	setAttr ".i2" -1;
select -ne :time1;
	setAttr ".o" 1;
	setAttr ".unw" 1;
select -ne :hardwareRenderingGlobals;
	setAttr ".otfna" -type "stringArray" 22 "NURBS Curves" "NURBS Surfaces" "Polygons" "Subdiv Surface" "Particles" "Particle Instance" "Fluids" "Strokes" "Image Planes" "UI" "Lights" "Cameras" "Locators" "Joints" "IK Handles" "Deformers" "Motion Trails" "Components" "Hair Systems" "Follicles" "Misc. UI" "Ornaments"  ;
	setAttr ".otfva" -type "Int32Array" 22 0 1 1 1 1 1
		 1 1 1 0 0 0 0 0 0 0 0 0
		 0 0 0 0 ;
	setAttr ".fprt" yes;
	setAttr ".rtfm" 1;
select -ne :renderPartition;
	setAttr -s 4 ".st";
select -ne :renderGlobalsList1;
select -ne :defaultShaderList1;
	setAttr -s 7 ".s";
select -ne :postProcessList1;
	setAttr -s 2 ".p";
select -ne :defaultRenderingList1;
select -ne :defaultTextureList1;
	setAttr -s 2 ".tx";
select -ne :standardSurface1;
	setAttr ".bc" -type "float3" 0.40000001 0.40000001 0.40000001 ;
	setAttr ".sr" 0.5;
select -ne :initialShadingGroup;
	setAttr ".ro" yes;
select -ne :initialParticleSE;
	setAttr ".ro" yes;
select -ne :defaultRenderGlobals;
	addAttr -ci true -h true -sn "dss" -ln "defaultSurfaceShader" -dt "string";
	setAttr ".dss" -type "string" "standardSurface1";
select -ne :defaultResolution;
	setAttr ".pa" 1;
select -ne :defaultColorMgtGlobals;
	setAttr ".cfe" yes;
	setAttr ".cfp" -type "string" "<MAYA_RESOURCES>/OCIO-configs/Maya2022-default/config.ocio";
	setAttr ".vtn" -type "string" "ACES 1.0 SDR-video (sRGB)";
	setAttr ".vn" -type "string" "ACES 1.0 SDR-video";
	setAttr ".dn" -type "string" "sRGB";
	setAttr ".wsn" -type "string" "ACEScg";
	setAttr ".otn" -type "string" "ACES 1.0 SDR-video (sRGB)";
	setAttr ".potn" -type "string" "ACES 1.0 SDR-video (sRGB)";
select -ne :hardwareRenderGlobals;
	setAttr ".ctrs" 256;
	setAttr ".btrs" 512;
select -ne :ikSystem;
connectAttr "Root_RestPosition.o3" "Root.t";
connectAttr "Root_CTRL.r" "Root.r";
connectAttr "Root_CTRL.s" "Root.s";
connectAttr "Body_RestPosition.o3" "Body.t";
connectAttr "Body_CTRL.r" "Body.r";
connectAttr "Body_CTRL.s" "Body.s";
connectAttr "BodyAccessory_RestPosition.o3" "BodyAccessory.t";
connectAttr "BodyAccessory_CTRL.r" "BodyAccessory.r";
connectAttr "BodyAccessory_CTRL.s" "BodyAccessory.s";
connectAttr "Back_RestPosition.o3" "Back.t";
connectAttr "Back_CTRL.r" "Back.r";
connectAttr "Back_CTRL.s" "Back.s";
connectAttr "Wings_RestPosition.o3" "Wings.t";
connectAttr "Wings_CTRL.r" "Wings.r";
connectAttr "Wings_CTRL.s" "Wings.s";
connectAttr "Body_CTRL.showWings" "Wings.v";
connectAttr "Opend_RestPosition.o3" "Opend.t";
connectAttr "Opend_CTRL.r" "Opend.r";
connectAttr "Opend_CTRL.s" "Opend.s";
connectAttr "ROpendWing_RestPosition.o3" "ROpendWing.t";
connectAttr "ROpendWing_CTRL.r" "ROpendWing.r";
connectAttr "ROpendWing_CTRL.s" "ROpendWing.s";
connectAttr "ROpendWing01_RestPosition.o3" "ROpendWing01.t";
connectAttr "ROpendWing01_CTRL.r" "ROpendWing01.r";
connectAttr "ROpendWing01_CTRL.s" "ROpendWing01.s";
connectAttr "LOpendWing_RestPosition.o3" "LOpendWing.t";
connectAttr "LOpendWing_CTRL.r" "LOpendWing.r";
connectAttr "LOpendWing_CTRL.s" "LOpendWing.s";
connectAttr "LOpendWing01_RestPosition.o3" "LOpendWing01.t";
connectAttr "LOpendWing01_CTRL.r" "LOpendWing01.r";
connectAttr "LOpendWing01_CTRL.s" "LOpendWing01.s";
connectAttr "Closed_RestPosition.o3" "Closed.t";
connectAttr "Closed_CTRL.r" "Closed.r";
connectAttr "Closed_CTRL.s" "Closed.s";
connectAttr "LClosedWing_RestPosition.o3" "LClosedWing.t";
connectAttr "LClosedWing_CTRL.r" "LClosedWing.r";
connectAttr "LClosedWing_CTRL.s" "LClosedWing.s";
connectAttr "RClosedWing_RestPosition.o3" "RClosedWing.t";
connectAttr "RClosedWing_CTRL.r" "RClosedWing.r";
connectAttr "RClosedWing_CTRL.s" "RClosedWing.s";
connectAttr "Butt_RestPosition.o3" "Butt.t";
connectAttr "Butt_CTRL.r" "Butt.r";
connectAttr "Butt_CTRL.s" "Butt.s";
connectAttr "Tail_RestPosition.o3" "Tail.t";
connectAttr "Tail_CTRL.r" "Tail.r";
connectAttr "Tail_CTRL.s" "Tail.s";
connectAttr "Body_CTRL.showHair" "Style09Tail_Preview.v";
connectAttr "BodyParts_RestPosition.o3" "BodyParts.t";
connectAttr "BodyParts_CTRL.r" "BodyParts.r";
connectAttr "BodyParts_CTRL.s" "BodyParts.s";
connectAttr "Legs_RestPosition.o3" "Legs.t";
connectAttr "Legs_CTRL.r" "Legs.r";
connectAttr "Legs_CTRL.s" "Legs.s";
connectAttr "ForeLegs_localPose.ot" "ForeLegs.t";
connectAttr "ForeLegs_localPose.or" "ForeLegs.r";
connectAttr "ForeLegs_CTRL.s" "ForeLegs.s";
connectAttr "LForeLeg_RestPosition.o3" "LForeLeg.t";
connectAttr "LForeLeg_IKFK.or" "LForeLeg.r";
connectAttr "LForeLeg_CTRL.s" "LForeLeg.s";
connectAttr "LFrontCalf_RestPosition.o3" "LFrontCalf.t";
connectAttr "LFrontCalf_IKFK.or" "LFrontCalf.r";
connectAttr "LFrontCalf_CTRL.s" "LFrontCalf.s";
connectAttr "LFrontHoof_RestPosition.o3" "LFrontHoof.t";
connectAttr "LFrontHoof_IKFK.or" "LFrontHoof.r";
connectAttr "LFrontHoof_CTRL.s" "LFrontHoof.s";
connectAttr "LFrontHoofLocator_RestPosition.o3" "LFrontHoofLocator.t";
connectAttr "LFrontHoofLocator_CTRL.r" "LFrontHoofLocator.r";
connectAttr "LFrontHoofLocator_CTRL.s" "LFrontHoofLocator.s";
connectAttr "RForeLeg_RestPosition.o3" "RForeLeg.t";
connectAttr "RForeLeg_IKFK.or" "RForeLeg.r";
connectAttr "RForeLeg_CTRL.s" "RForeLeg.s";
connectAttr "RFrontCalf_RestPosition.o3" "RFrontCalf.t";
connectAttr "RFrontCalf_IKFK.or" "RFrontCalf.r";
connectAttr "RFrontCalf_CTRL.s" "RFrontCalf.s";
connectAttr "RFrontHoof_RestPosition.o3" "RFrontHoof.t";
connectAttr "RFrontHoof_IKFK.or" "RFrontHoof.r";
connectAttr "RFrontHoof_CTRL.s" "RFrontHoof.s";
connectAttr "RFrontHoofLocator_RestPosition.o3" "RFrontHoofLocator.t";
connectAttr "RFrontHoofLocator_CTRL.r" "RFrontHoofLocator.r";
connectAttr "RFrontHoofLocator_CTRL.s" "RFrontHoofLocator.s";
connectAttr "HindLegs_localPose.ot" "HindLegs.t";
connectAttr "HindLegs_localPose.or" "HindLegs.r";
connectAttr "HindLegs_CTRL.s" "HindLegs.s";
connectAttr "RHindLeg_RestPosition.o3" "RHindLeg.t";
connectAttr "RHindLeg_IKFK.or" "RHindLeg.r";
connectAttr "RHindLeg_CTRL.s" "RHindLeg.s";
connectAttr "RHindCalf_RestPosition.o3" "RHindCalf.t";
connectAttr "RHindCalf_IKFK.or" "RHindCalf.r";
connectAttr "RHindCalf_CTRL.s" "RHindCalf.s";
connectAttr "RHindHoof_RestPosition.o3" "RHindHoof.t";
connectAttr "RHindHoof_IKFK.or" "RHindHoof.r";
connectAttr "RHindHoof_CTRL.s" "RHindHoof.s";
connectAttr "LHindLeg_RestPosition.o3" "LHindLeg.t";
connectAttr "LHindLeg_IKFK.or" "LHindLeg.r";
connectAttr "LHindLeg_CTRL.s" "LHindLeg.s";
connectAttr "LHindCalf_RestPosition.o3" "LHindCalf.t";
connectAttr "LHindCalf_IKFK.or" "LHindCalf.r";
connectAttr "LHindCalf_CTRL.s" "LHindCalf.s";
connectAttr "LHindHoof_RestPosition.o3" "LHindHoof.t";
connectAttr "LHindHoof_IKFK.or" "LHindHoof.r";
connectAttr "LHindHoof_CTRL.s" "LHindHoof.s";
connectAttr "Neck_RestPosition.o3" "Neck.t";
connectAttr "Neck_CTRL.r" "Neck.r";
connectAttr "Neck_CTRL.s" "Neck.s";
connectAttr "Head_RestPosition.o3" "Head.t";
connectAttr "Head_localPose.or" "Head.r";
connectAttr "Head_CTRL.s" "Head.s";
connectAttr "Accessories_RestPosition.o3" "Accessories.t";
connectAttr "Accessories_CTRL.r" "Accessories.r";
connectAttr "Accessories_CTRL.s" "Accessories.s";
connectAttr "Top_RestPosition.o3" "Top.t";
connectAttr "Top_CTRL.r" "Top.r";
connectAttr "Top_CTRL.s" "Top.s";
connectAttr "Horn_RestPosition.o3" "Horn.t";
connectAttr "Horn_CTRL.r" "Horn.r";
connectAttr "Horn_CTRL.s" "Horn.s";
connectAttr "Body_CTRL.showHorn" "Horn.v";
connectAttr "Ears_RestPosition.o3" "Ears.t";
connectAttr "Ears_CTRL.r" "Ears.r";
connectAttr "Ears_CTRL.s" "Ears.s";
connectAttr "LeftEar_RestPosition.o3" "LeftEar.t";
connectAttr "LeftEar_CTRL.r" "LeftEar.r";
connectAttr "LeftEar_CTRL.s" "LeftEar.s";
connectAttr "RightEar_RestPosition.o3" "RightEar.t";
connectAttr "RightEar_CTRL.r" "RightEar.r";
connectAttr "RightEar_CTRL.s" "RightEar.s";
connectAttr "Mane_RestPosition.o3" "Mane.t";
connectAttr "Mane_CTRL.r" "Mane.r";
connectAttr "Mane_CTRL.s" "Mane.s";
connectAttr "FrontMane_RestPosition.o3" "FrontMane.t";
connectAttr "FrontMane_CTRL.r" "FrontMane.r";
connectAttr "FrontMane_CTRL.s" "FrontMane.s";
connectAttr "Body_CTRL.showHair" "Style09FrontMane_Preview.v";
connectAttr "BackMane_RestPosition.o3" "BackMane.t";
connectAttr "BackMane_CTRL.r" "BackMane.r";
connectAttr "BackMane_CTRL.s" "BackMane.s";
connectAttr "Body_CTRL.showHair" "Style09BackMane_Preview.v";
connectAttr "Front_RestPosition.o3" "Front.t";
connectAttr "Front_CTRL.r" "Front.r";
connectAttr "Front_CTRL.s" "Front.s";
connectAttr "Nose_RestPosition.o3" "Nose.t";
connectAttr "Nose_CTRL.r" "Nose.r";
connectAttr "Nose_CTRL.s" "Nose.s";
connectAttr "Face_RestPosition.o3" "Face.t";
connectAttr "Face_CTRL.r" "Face.r";
connectAttr "Face_CTRL.s" "Face.s";
connectAttr "Emotions_RestPosition.o3" "Emotions.t";
connectAttr "Emotions_CTRL.r" "Emotions.r";
connectAttr "Emotions_CTRL.s" "Emotions.s";
connectAttr "emot_RestPosition.o3" "emot.t";
connectAttr "emot_CTRL.r" "emot.r";
connectAttr "emot_CTRL.s" "emot.s";
connectAttr "Common_RestPosition.o3" "Common.t";
connectAttr "Common_CTRL.r" "Common.r";
connectAttr "Common_CTRL.s" "Common.s";
connectAttr "CommonFace_RestPosition.o3" "CommonFace.t";
connectAttr "CommonFace_CTRL.r" "CommonFace.r";
connectAttr "CommonFace_CTRL.s" "CommonFace.s";
connectAttr "CommonFace_faceSwitch.ocr" "CommonFace.v";
connectAttr "leye_RestPosition.o3" "leye.t";
connectAttr "leye_CTRL.r" "leye.r";
connectAttr "leye_CTRL.s" "leye.s";
connectAttr "reye_RestPosition.o3" "reye.t";
connectAttr "reye_CTRL.r" "reye.r";
connectAttr "reye_CTRL.s" "reye.s";
connectAttr "Smeile_RestPosition.o3" "Smeile.t";
connectAttr "Smeile_CTRL.r" "Smeile.r";
connectAttr "Smeile_CTRL.s" "Smeile.s";
connectAttr "Smeile_faceSwitch.ocr" "Smeile.v";
connectAttr "close_RestPosition.o3" "close.t";
connectAttr "close_CTRL.r" "close.r";
connectAttr "close_CTRL.s" "close.s";
connectAttr "close_faceSwitch.ocr" "close.v";
connectAttr "Body_CTRL.showWings" "Wings_CTRL.v";
connectAttr "OpenWingSwitch.ox" "Opend_CTRL.sx";
connectAttr "OpenWingSwitch.ox" "Opend_CTRL.sy";
connectAttr "OpenWingSwitch.ox" "Opend_CTRL.sz";
connectAttr "OpenWingSwitch.ox" "Opend_CTRL.v";
connectAttr "Body_CTRL.wingPose" "Closed_CTRL.sx";
connectAttr "Body_CTRL.wingPose" "Closed_CTRL.sy";
connectAttr "Body_CTRL.wingPose" "Closed_CTRL.sz";
connectAttr "Body_CTRL.wingPose" "Closed_CTRL.v";
connectAttr "Body_CTRL.showHair" "Tail_CTRL.v";
connectAttr "LFrontHoof_IKJ_orientConstraint1.crx" "LFrontHoof_IKJ.rx";
connectAttr "LFrontHoof_IKJ_orientConstraint1.cry" "LFrontHoof_IKJ.ry";
connectAttr "LFrontHoof_IKJ_orientConstraint1.crz" "LFrontHoof_IKJ.rz";
connectAttr "LFrontHoof_IKJ.ro" "LFrontHoof_IKJ_orientConstraint1.cro";
connectAttr "LFrontHoof_IKJ.pim" "LFrontHoof_IKJ_orientConstraint1.cpim";
connectAttr "LFrontHoof_IKJ.jo" "LFrontHoof_IKJ_orientConstraint1.cjo";
connectAttr "LFrontHoof_IKJ.is" "LFrontHoof_IKJ_orientConstraint1.is";
connectAttr "LFrontIK_CTRL.r" "LFrontHoof_IKJ_orientConstraint1.tg[0].tr";
connectAttr "LFrontIK_CTRL.ro" "LFrontHoof_IKJ_orientConstraint1.tg[0].tro";
connectAttr "LFrontIK_CTRL.pm" "LFrontHoof_IKJ_orientConstraint1.tg[0].tpm";
connectAttr "LFrontHoof_IKJ_orientConstraint1.w0" "LFrontHoof_IKJ_orientConstraint1.tg[0].tw"
		;
connectAttr "LFrontHoof_IKJ.tx" "effector1.tx";
connectAttr "LFrontHoof_IKJ.ty" "effector1.ty";
connectAttr "LFrontHoof_IKJ.tz" "effector1.tz";
connectAttr "LFrontHoof_IKJ.opm" "effector1.opm";
connectAttr "RFrontHoof_IKJ_orientConstraint1.crx" "RFrontHoof_IKJ.rx";
connectAttr "RFrontHoof_IKJ_orientConstraint1.cry" "RFrontHoof_IKJ.ry";
connectAttr "RFrontHoof_IKJ_orientConstraint1.crz" "RFrontHoof_IKJ.rz";
connectAttr "RFrontHoof_IKJ.ro" "RFrontHoof_IKJ_orientConstraint1.cro";
connectAttr "RFrontHoof_IKJ.pim" "RFrontHoof_IKJ_orientConstraint1.cpim";
connectAttr "RFrontHoof_IKJ.jo" "RFrontHoof_IKJ_orientConstraint1.cjo";
connectAttr "RFrontHoof_IKJ.is" "RFrontHoof_IKJ_orientConstraint1.is";
connectAttr "RFrontIK_CTRL.r" "RFrontHoof_IKJ_orientConstraint1.tg[0].tr";
connectAttr "RFrontIK_CTRL.ro" "RFrontHoof_IKJ_orientConstraint1.tg[0].tro";
connectAttr "RFrontIK_CTRL.pm" "RFrontHoof_IKJ_orientConstraint1.tg[0].tpm";
connectAttr "RFrontHoof_IKJ_orientConstraint1.w0" "RFrontHoof_IKJ_orientConstraint1.tg[0].tw"
		;
connectAttr "RFrontHoof_IKJ.tx" "effector3.tx";
connectAttr "RFrontHoof_IKJ.ty" "effector3.ty";
connectAttr "RFrontHoof_IKJ.tz" "effector3.tz";
connectAttr "RFrontHoof_IKJ.opm" "effector3.opm";
connectAttr "LHindHoof_IKJ_orientConstraint1.crx" "LHindHoof_IKJ.rx";
connectAttr "LHindHoof_IKJ_orientConstraint1.cry" "LHindHoof_IKJ.ry";
connectAttr "LHindHoof_IKJ_orientConstraint1.crz" "LHindHoof_IKJ.rz";
connectAttr "LHindHoof_IKJ.ro" "LHindHoof_IKJ_orientConstraint1.cro";
connectAttr "LHindHoof_IKJ.pim" "LHindHoof_IKJ_orientConstraint1.cpim";
connectAttr "LHindHoof_IKJ.jo" "LHindHoof_IKJ_orientConstraint1.cjo";
connectAttr "LHindHoof_IKJ.is" "LHindHoof_IKJ_orientConstraint1.is";
connectAttr "LHindIK_CTRL.r" "LHindHoof_IKJ_orientConstraint1.tg[0].tr";
connectAttr "LHindIK_CTRL.ro" "LHindHoof_IKJ_orientConstraint1.tg[0].tro";
connectAttr "LHindIK_CTRL.pm" "LHindHoof_IKJ_orientConstraint1.tg[0].tpm";
connectAttr "LHindHoof_IKJ_orientConstraint1.w0" "LHindHoof_IKJ_orientConstraint1.tg[0].tw"
		;
connectAttr "LHindHoof_IKJ.tx" "effector2.tx";
connectAttr "LHindHoof_IKJ.ty" "effector2.ty";
connectAttr "LHindHoof_IKJ.tz" "effector2.tz";
connectAttr "LHindHoof_IKJ.opm" "effector2.opm";
connectAttr "RHindHoof_IKJ_orientConstraint1.crx" "RHindHoof_IKJ.rx";
connectAttr "RHindHoof_IKJ_orientConstraint1.cry" "RHindHoof_IKJ.ry";
connectAttr "RHindHoof_IKJ_orientConstraint1.crz" "RHindHoof_IKJ.rz";
connectAttr "RHindHoof_IKJ.ro" "RHindHoof_IKJ_orientConstraint1.cro";
connectAttr "RHindHoof_IKJ.pim" "RHindHoof_IKJ_orientConstraint1.cpim";
connectAttr "RHindHoof_IKJ.jo" "RHindHoof_IKJ_orientConstraint1.cjo";
connectAttr "RHindHoof_IKJ.is" "RHindHoof_IKJ_orientConstraint1.is";
connectAttr "RHindIK_CTRL.r" "RHindHoof_IKJ_orientConstraint1.tg[0].tr";
connectAttr "RHindIK_CTRL.ro" "RHindHoof_IKJ_orientConstraint1.tg[0].tro";
connectAttr "RHindIK_CTRL.pm" "RHindHoof_IKJ_orientConstraint1.tg[0].tpm";
connectAttr "RHindHoof_IKJ_orientConstraint1.w0" "RHindHoof_IKJ_orientConstraint1.tg[0].tw"
		;
connectAttr "RHindHoof_IKJ.tx" "effector4.tx";
connectAttr "RHindHoof_IKJ.ty" "effector4.ty";
connectAttr "RHindHoof_IKJ.tz" "effector4.tz";
connectAttr "RHindHoof_IKJ.opm" "effector4.opm";
connectAttr "Head_spaceBlend.or" "Head_ZERO.r";
connectAttr "Body_CTRL.showHorn" "Horn_CTRL.v";
connectAttr "Body_CTRL.showHair" "FrontMane_CTRL.v";
connectAttr "Body_CTRL.showHair" "BackMane_CTRL.v";
connectAttr "CommonFace_faceSwitch.ocr" "CommonFace_CTRL.sx";
connectAttr "CommonFace_faceSwitch.ocr" "CommonFace_CTRL.sy";
connectAttr "CommonFace_faceSwitch.ocr" "CommonFace_CTRL.sz";
connectAttr "Smeile_faceSwitch.ocr" "Smeile_CTRL.sx";
connectAttr "Smeile_faceSwitch.ocr" "Smeile_CTRL.sy";
connectAttr "Smeile_faceSwitch.ocr" "Smeile_CTRL.sz";
connectAttr "close_faceSwitch.ocr" "close_CTRL.sx";
connectAttr "close_faceSwitch.ocr" "close_CTRL.sy";
connectAttr "close_faceSwitch.ocr" "close_CTRL.sz";
connectAttr "LForeLeg_IKJ.msg" "LFront_IKHandle.hsj";
connectAttr "effector1.hp" "LFront_IKHandle.hee";
connectAttr "ikRPsolver.msg" "LFront_IKHandle.hsv";
connectAttr "LFront_IKHandle_pointConstraint1.ctx" "LFront_IKHandle.tx";
connectAttr "LFront_IKHandle_pointConstraint1.cty" "LFront_IKHandle.ty";
connectAttr "LFront_IKHandle_pointConstraint1.ctz" "LFront_IKHandle.tz";
connectAttr "LFront_IKHandle_poleVectorConstraint1.ctx" "LFront_IKHandle.pvx";
connectAttr "LFront_IKHandle_poleVectorConstraint1.cty" "LFront_IKHandle.pvy";
connectAttr "LFront_IKHandle_poleVectorConstraint1.ctz" "LFront_IKHandle.pvz";
connectAttr "LFront_IKHandle.pim" "LFront_IKHandle_pointConstraint1.cpim";
connectAttr "LFront_IKHandle.rp" "LFront_IKHandle_pointConstraint1.crp";
connectAttr "LFront_IKHandle.rpt" "LFront_IKHandle_pointConstraint1.crt";
connectAttr "LFrontIK_CTRL.t" "LFront_IKHandle_pointConstraint1.tg[0].tt";
connectAttr "LFrontIK_CTRL.rp" "LFront_IKHandle_pointConstraint1.tg[0].trp";
connectAttr "LFrontIK_CTRL.rpt" "LFront_IKHandle_pointConstraint1.tg[0].trt";
connectAttr "LFrontIK_CTRL.pm" "LFront_IKHandle_pointConstraint1.tg[0].tpm";
connectAttr "LFront_IKHandle_pointConstraint1.w0" "LFront_IKHandle_pointConstraint1.tg[0].tw"
		;
connectAttr "LFront_IKHandle.pim" "LFront_IKHandle_poleVectorConstraint1.cpim";
connectAttr "LForeLeg_IKJ.pm" "LFront_IKHandle_poleVectorConstraint1.ps";
connectAttr "LForeLeg_IKJ.t" "LFront_IKHandle_poleVectorConstraint1.crp";
connectAttr "LFrontPole_CTRL.t" "LFront_IKHandle_poleVectorConstraint1.tg[0].tt"
		;
connectAttr "LFrontPole_CTRL.rp" "LFront_IKHandle_poleVectorConstraint1.tg[0].trp"
		;
connectAttr "LFrontPole_CTRL.rpt" "LFront_IKHandle_poleVectorConstraint1.tg[0].trt"
		;
connectAttr "LFrontPole_CTRL.pm" "LFront_IKHandle_poleVectorConstraint1.tg[0].tpm"
		;
connectAttr "LFront_IKHandle_poleVectorConstraint1.w0" "LFront_IKHandle_poleVectorConstraint1.tg[0].tw"
		;
connectAttr "LHindLeg_IKJ.msg" "LHind_IKHandle.hsj";
connectAttr "effector2.hp" "LHind_IKHandle.hee";
connectAttr "ikRPsolver.msg" "LHind_IKHandle.hsv";
connectAttr "LHind_IKHandle_pointConstraint1.ctx" "LHind_IKHandle.tx";
connectAttr "LHind_IKHandle_pointConstraint1.cty" "LHind_IKHandle.ty";
connectAttr "LHind_IKHandle_pointConstraint1.ctz" "LHind_IKHandle.tz";
connectAttr "LHind_IKHandle_poleVectorConstraint1.ctx" "LHind_IKHandle.pvx";
connectAttr "LHind_IKHandle_poleVectorConstraint1.cty" "LHind_IKHandle.pvy";
connectAttr "LHind_IKHandle_poleVectorConstraint1.ctz" "LHind_IKHandle.pvz";
connectAttr "LHind_IKHandle.pim" "LHind_IKHandle_pointConstraint1.cpim";
connectAttr "LHind_IKHandle.rp" "LHind_IKHandle_pointConstraint1.crp";
connectAttr "LHind_IKHandle.rpt" "LHind_IKHandle_pointConstraint1.crt";
connectAttr "LHindIK_CTRL.t" "LHind_IKHandle_pointConstraint1.tg[0].tt";
connectAttr "LHindIK_CTRL.rp" "LHind_IKHandle_pointConstraint1.tg[0].trp";
connectAttr "LHindIK_CTRL.rpt" "LHind_IKHandle_pointConstraint1.tg[0].trt";
connectAttr "LHindIK_CTRL.pm" "LHind_IKHandle_pointConstraint1.tg[0].tpm";
connectAttr "LHind_IKHandle_pointConstraint1.w0" "LHind_IKHandle_pointConstraint1.tg[0].tw"
		;
connectAttr "LHind_IKHandle.pim" "LHind_IKHandle_poleVectorConstraint1.cpim";
connectAttr "LHindLeg_IKJ.pm" "LHind_IKHandle_poleVectorConstraint1.ps";
connectAttr "LHindLeg_IKJ.t" "LHind_IKHandle_poleVectorConstraint1.crp";
connectAttr "LHindPole_CTRL.t" "LHind_IKHandle_poleVectorConstraint1.tg[0].tt";
connectAttr "LHindPole_CTRL.rp" "LHind_IKHandle_poleVectorConstraint1.tg[0].trp"
		;
connectAttr "LHindPole_CTRL.rpt" "LHind_IKHandle_poleVectorConstraint1.tg[0].trt"
		;
connectAttr "LHindPole_CTRL.pm" "LHind_IKHandle_poleVectorConstraint1.tg[0].tpm"
		;
connectAttr "LHind_IKHandle_poleVectorConstraint1.w0" "LHind_IKHandle_poleVectorConstraint1.tg[0].tw"
		;
connectAttr "RForeLeg_IKJ.msg" "RFront_IKHandle.hsj";
connectAttr "effector3.hp" "RFront_IKHandle.hee";
connectAttr "ikRPsolver.msg" "RFront_IKHandle.hsv";
connectAttr "RFront_IKHandle_pointConstraint1.ctx" "RFront_IKHandle.tx";
connectAttr "RFront_IKHandle_pointConstraint1.cty" "RFront_IKHandle.ty";
connectAttr "RFront_IKHandle_pointConstraint1.ctz" "RFront_IKHandle.tz";
connectAttr "RFront_IKHandle_poleVectorConstraint1.ctx" "RFront_IKHandle.pvx";
connectAttr "RFront_IKHandle_poleVectorConstraint1.cty" "RFront_IKHandle.pvy";
connectAttr "RFront_IKHandle_poleVectorConstraint1.ctz" "RFront_IKHandle.pvz";
connectAttr "RFront_IKHandle.pim" "RFront_IKHandle_pointConstraint1.cpim";
connectAttr "RFront_IKHandle.rp" "RFront_IKHandle_pointConstraint1.crp";
connectAttr "RFront_IKHandle.rpt" "RFront_IKHandle_pointConstraint1.crt";
connectAttr "RFrontIK_CTRL.t" "RFront_IKHandle_pointConstraint1.tg[0].tt";
connectAttr "RFrontIK_CTRL.rp" "RFront_IKHandle_pointConstraint1.tg[0].trp";
connectAttr "RFrontIK_CTRL.rpt" "RFront_IKHandle_pointConstraint1.tg[0].trt";
connectAttr "RFrontIK_CTRL.pm" "RFront_IKHandle_pointConstraint1.tg[0].tpm";
connectAttr "RFront_IKHandle_pointConstraint1.w0" "RFront_IKHandle_pointConstraint1.tg[0].tw"
		;
connectAttr "RFront_IKHandle.pim" "RFront_IKHandle_poleVectorConstraint1.cpim";
connectAttr "RForeLeg_IKJ.pm" "RFront_IKHandle_poleVectorConstraint1.ps";
connectAttr "RForeLeg_IKJ.t" "RFront_IKHandle_poleVectorConstraint1.crp";
connectAttr "RFrontPole_CTRL.t" "RFront_IKHandle_poleVectorConstraint1.tg[0].tt"
		;
connectAttr "RFrontPole_CTRL.rp" "RFront_IKHandle_poleVectorConstraint1.tg[0].trp"
		;
connectAttr "RFrontPole_CTRL.rpt" "RFront_IKHandle_poleVectorConstraint1.tg[0].trt"
		;
connectAttr "RFrontPole_CTRL.pm" "RFront_IKHandle_poleVectorConstraint1.tg[0].tpm"
		;
connectAttr "RFront_IKHandle_poleVectorConstraint1.w0" "RFront_IKHandle_poleVectorConstraint1.tg[0].tw"
		;
connectAttr "RHindLeg_IKJ.msg" "RHind_IKHandle.hsj";
connectAttr "effector4.hp" "RHind_IKHandle.hee";
connectAttr "ikRPsolver.msg" "RHind_IKHandle.hsv";
connectAttr "RHind_IKHandle_pointConstraint1.ctx" "RHind_IKHandle.tx";
connectAttr "RHind_IKHandle_pointConstraint1.cty" "RHind_IKHandle.ty";
connectAttr "RHind_IKHandle_pointConstraint1.ctz" "RHind_IKHandle.tz";
connectAttr "RHind_IKHandle_poleVectorConstraint1.ctx" "RHind_IKHandle.pvx";
connectAttr "RHind_IKHandle_poleVectorConstraint1.cty" "RHind_IKHandle.pvy";
connectAttr "RHind_IKHandle_poleVectorConstraint1.ctz" "RHind_IKHandle.pvz";
connectAttr "RHind_IKHandle.pim" "RHind_IKHandle_pointConstraint1.cpim";
connectAttr "RHind_IKHandle.rp" "RHind_IKHandle_pointConstraint1.crp";
connectAttr "RHind_IKHandle.rpt" "RHind_IKHandle_pointConstraint1.crt";
connectAttr "RHindIK_CTRL.t" "RHind_IKHandle_pointConstraint1.tg[0].tt";
connectAttr "RHindIK_CTRL.rp" "RHind_IKHandle_pointConstraint1.tg[0].trp";
connectAttr "RHindIK_CTRL.rpt" "RHind_IKHandle_pointConstraint1.tg[0].trt";
connectAttr "RHindIK_CTRL.pm" "RHind_IKHandle_pointConstraint1.tg[0].tpm";
connectAttr "RHind_IKHandle_pointConstraint1.w0" "RHind_IKHandle_pointConstraint1.tg[0].tw"
		;
connectAttr "RHind_IKHandle.pim" "RHind_IKHandle_poleVectorConstraint1.cpim";
connectAttr "RHindLeg_IKJ.pm" "RHind_IKHandle_poleVectorConstraint1.ps";
connectAttr "RHindLeg_IKJ.t" "RHind_IKHandle_poleVectorConstraint1.crp";
connectAttr "RHindPole_CTRL.t" "RHind_IKHandle_poleVectorConstraint1.tg[0].tt";
connectAttr "RHindPole_CTRL.rp" "RHind_IKHandle_poleVectorConstraint1.tg[0].trp"
		;
connectAttr "RHindPole_CTRL.rpt" "RHind_IKHandle_poleVectorConstraint1.tg[0].trt"
		;
connectAttr "RHindPole_CTRL.pm" "RHind_IKHandle_poleVectorConstraint1.tg[0].tpm"
		;
connectAttr "RHind_IKHandle_poleVectorConstraint1.w0" "RHind_IKHandle_poleVectorConstraint1.tg[0].tw"
		;
relationship "link" ":lightLinker1" ":initialShadingGroup.message" ":defaultLightSet.message";
relationship "link" ":lightLinker1" ":initialParticleSE.message" ":defaultLightSet.message";
relationship "link" ":lightLinker1" "MareBodySG.message" ":defaultLightSet.message";
relationship "link" ":lightLinker1" "MareHairSG.message" ":defaultLightSet.message";
relationship "shadowLink" ":lightLinker1" ":initialShadingGroup.message" ":defaultLightSet.message";
relationship "shadowLink" ":lightLinker1" ":initialParticleSE.message" ":defaultLightSet.message";
relationship "shadowLink" ":lightLinker1" "MareBodySG.message" ":defaultLightSet.message";
relationship "shadowLink" ":lightLinker1" "MareHairSG.message" ":defaultLightSet.message";
connectAttr "layerManager.dli[0]" "defaultLayer.id";
connectAttr "renderLayerManager.rlmi[0]" "defaultRenderLayer.rlid";
connectAttr "MareBody_MAT.oc" "MareBodySG.ss";
connectAttr "polySurfaceShape1.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape2.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape3.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape4.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape5.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape6.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape7.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape8.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape9.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape10.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape11.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape12.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape13.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape14.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape15.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape16.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape17.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape18.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape19.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape20.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape21.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape22.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape23.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape24.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape25.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape26.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape27.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape28.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape29.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape30.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape31.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape32.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape33.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape34.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape35.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape36.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape39.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape40.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape41.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape42.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape43.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape44.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape45.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape48.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape49.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape50.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape51.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape52.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape53.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape54.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape55.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape56.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape57.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape58.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape59.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape60.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape61.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape62.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape90.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape91.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape92.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape93.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape94.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape95.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape96.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape97.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape98.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape99.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape100.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape101.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape102.iog" "MareBodySG.dsm" -na;
connectAttr "polySurfaceShape103.iog" "MareBodySG.dsm" -na;
connectAttr "MareBodySG.msg" "materialInfo1.sg";
connectAttr "MareBody_PNG.oc" "MareBody_MAT.c";
connectAttr "MareBody_PNG.ot" "MareBody_MAT.it";
connectAttr ":defaultColorMgtGlobals.cme" "MareBody_PNG.cme";
connectAttr ":defaultColorMgtGlobals.cfe" "MareBody_PNG.cmcf";
connectAttr ":defaultColorMgtGlobals.cfp" "MareBody_PNG.cmcp";
connectAttr ":defaultColorMgtGlobals.wsn" "MareBody_PNG.ws";
connectAttr "Root_CTRL.t" "Root_RestPosition.i3[1]";
connectAttr "Body_CTRL.t" "Body_RestPosition.i3[1]";
connectAttr "BodyAccessory_CTRL.t" "BodyAccessory_RestPosition.i3[1]";
connectAttr "Back_CTRL.t" "Back_RestPosition.i3[1]";
connectAttr "Wings_CTRL.t" "Wings_RestPosition.i3[1]";
connectAttr "Opend_CTRL.t" "Opend_RestPosition.i3[1]";
connectAttr "ROpendWing_CTRL.t" "ROpendWing_RestPosition.i3[1]";
connectAttr "ROpendWing01_CTRL.t" "ROpendWing01_RestPosition.i3[1]";
connectAttr "LOpendWing_CTRL.t" "LOpendWing_RestPosition.i3[1]";
connectAttr "LOpendWing01_CTRL.t" "LOpendWing01_RestPosition.i3[1]";
connectAttr "Closed_CTRL.t" "Closed_RestPosition.i3[1]";
connectAttr "LClosedWing_CTRL.t" "LClosedWing_RestPosition.i3[1]";
connectAttr "RClosedWing_CTRL.t" "RClosedWing_RestPosition.i3[1]";
connectAttr "BodyParts_CTRL.t" "BodyParts_RestPosition.i3[1]";
connectAttr "Legs_CTRL.t" "Legs_RestPosition.i3[1]";
connectAttr "ForeLegs_CTRL.t" "ForeLegs_RestPosition.i3[1]";
connectAttr "LForeLeg_CTRL.t" "LForeLeg_RestPosition.i3[1]";
connectAttr "LFrontCalf_CTRL.t" "LFrontCalf_RestPosition.i3[1]";
connectAttr "LFrontCalf_ikPin.o" "LFrontCalf_RestPosition.i3[2]";
connectAttr "LFrontHoof_CTRL.t" "LFrontHoof_RestPosition.i3[1]";
connectAttr "LFrontHoof_seam.o" "LFrontHoof_RestPosition.i3[2]";
connectAttr "LFrontHoofLocator_CTRL.t" "LFrontHoofLocator_RestPosition.i3[1]";
connectAttr "RForeLeg_CTRL.t" "RForeLeg_RestPosition.i3[1]";
connectAttr "RFrontCalf_CTRL.t" "RFrontCalf_RestPosition.i3[1]";
connectAttr "RFrontCalf_ikPin.o" "RFrontCalf_RestPosition.i3[2]";
connectAttr "RFrontHoof_CTRL.t" "RFrontHoof_RestPosition.i3[1]";
connectAttr "RFrontHoof_seam.o" "RFrontHoof_RestPosition.i3[2]";
connectAttr "RFrontHoofLocator_CTRL.t" "RFrontHoofLocator_RestPosition.i3[1]";
connectAttr "HindLegs_CTRL.t" "HindLegs_RestPosition.i3[1]";
connectAttr "RHindLeg_CTRL.t" "RHindLeg_RestPosition.i3[1]";
connectAttr "RHindCalf_CTRL.t" "RHindCalf_RestPosition.i3[1]";
connectAttr "RHindCalf_ikPin.o" "RHindCalf_RestPosition.i3[2]";
connectAttr "RHindHoof_CTRL.t" "RHindHoof_RestPosition.i3[1]";
connectAttr "RHindHoof_seam.o" "RHindHoof_RestPosition.i3[2]";
connectAttr "LHindLeg_CTRL.t" "LHindLeg_RestPosition.i3[1]";
connectAttr "LHindCalf_CTRL.t" "LHindCalf_RestPosition.i3[1]";
connectAttr "LHindCalf_ikPin.o" "LHindCalf_RestPosition.i3[2]";
connectAttr "LHindHoof_CTRL.t" "LHindHoof_RestPosition.i3[1]";
connectAttr "LHindHoof_seam.o" "LHindHoof_RestPosition.i3[2]";
connectAttr "Neck_CTRL.t" "Neck_RestPosition.i3[1]";
connectAttr "Head_CTRL.t" "Head_RestPosition.i3[1]";
connectAttr "Accessories_CTRL.t" "Accessories_RestPosition.i3[1]";
connectAttr "Top_CTRL.t" "Top_RestPosition.i3[1]";
connectAttr "Horn_CTRL.t" "Horn_RestPosition.i3[1]";
connectAttr "Ears_CTRL.t" "Ears_RestPosition.i3[1]";
connectAttr "LeftEar_CTRL.t" "LeftEar_RestPosition.i3[1]";
connectAttr "RightEar_CTRL.t" "RightEar_RestPosition.i3[1]";
connectAttr "Front_CTRL.t" "Front_RestPosition.i3[1]";
connectAttr "Nose_CTRL.t" "Nose_RestPosition.i3[1]";
connectAttr "Face_CTRL.t" "Face_RestPosition.i3[1]";
connectAttr "Emotions_CTRL.t" "Emotions_RestPosition.i3[1]";
connectAttr "emot_CTRL.t" "emot_RestPosition.i3[1]";
connectAttr "Common_CTRL.t" "Common_RestPosition.i3[1]";
connectAttr "CommonFace_CTRL.t" "CommonFace_RestPosition.i3[1]";
connectAttr "leye_CTRL.t" "leye_RestPosition.i3[1]";
connectAttr "reye_CTRL.t" "reye_RestPosition.i3[1]";
connectAttr "Body_CTRL.wingPose" "OpenWingSwitch.ix";
connectAttr "LForeLeg_CTRL.r" "LForeLeg_IKFK.ir1";
connectAttr "LForeLeg_IKJ.r" "LForeLeg_IKFK.ir2";
connectAttr "LFrontIK_CTRL.ikBlend" "LForeLeg_IKFK.w";
connectAttr "LFrontCalf_CTRL.r" "LFrontCalf_IKFK.ir1";
connectAttr "LFrontCalf_IKJ.r" "LFrontCalf_IKFK.ir2";
connectAttr "LFrontIK_CTRL.ikBlend" "LFrontCalf_IKFK.w";
connectAttr "LFrontHoof_CTRL.r" "LFrontHoof_IKFK.ir1";
connectAttr "LFrontHoof_IKJ.r" "LFrontHoof_IKFK.ir2";
connectAttr "LFrontIK_CTRL.ikBlend" "LFrontHoof_IKFK.w";
connectAttr "LHindLeg_CTRL.r" "LHindLeg_IKFK.ir1";
connectAttr "LHindLeg_IKJ.r" "LHindLeg_IKFK.ir2";
connectAttr "LHindIK_CTRL.ikBlend" "LHindLeg_IKFK.w";
connectAttr "LHindCalf_CTRL.r" "LHindCalf_IKFK.ir1";
connectAttr "LHindCalf_IKJ.r" "LHindCalf_IKFK.ir2";
connectAttr "LHindIK_CTRL.ikBlend" "LHindCalf_IKFK.w";
connectAttr "LHindHoof_CTRL.r" "LHindHoof_IKFK.ir1";
connectAttr "LHindHoof_IKJ.r" "LHindHoof_IKFK.ir2";
connectAttr "LHindIK_CTRL.ikBlend" "LHindHoof_IKFK.w";
connectAttr "RForeLeg_CTRL.r" "RForeLeg_IKFK.ir1";
connectAttr "RForeLeg_IKJ.r" "RForeLeg_IKFK.ir2";
connectAttr "RFrontIK_CTRL.ikBlend" "RForeLeg_IKFK.w";
connectAttr "RFrontCalf_CTRL.r" "RFrontCalf_IKFK.ir1";
connectAttr "RFrontCalf_IKJ.r" "RFrontCalf_IKFK.ir2";
connectAttr "RFrontIK_CTRL.ikBlend" "RFrontCalf_IKFK.w";
connectAttr "RFrontHoof_CTRL.r" "RFrontHoof_IKFK.ir1";
connectAttr "RFrontHoof_IKJ.r" "RFrontHoof_IKFK.ir2";
connectAttr "RFrontIK_CTRL.ikBlend" "RFrontHoof_IKFK.w";
connectAttr "RHindLeg_CTRL.r" "RHindLeg_IKFK.ir1";
connectAttr "RHindLeg_IKJ.r" "RHindLeg_IKFK.ir2";
connectAttr "RHindIK_CTRL.ikBlend" "RHindLeg_IKFK.w";
connectAttr "RHindCalf_CTRL.r" "RHindCalf_IKFK.ir1";
connectAttr "RHindCalf_IKJ.r" "RHindCalf_IKFK.ir2";
connectAttr "RHindIK_CTRL.ikBlend" "RHindCalf_IKFK.w";
connectAttr "RHindHoof_CTRL.r" "RHindHoof_IKFK.ir1";
connectAttr "RHindHoof_IKJ.r" "RHindHoof_IKFK.ir2";
connectAttr "RHindIK_CTRL.ikBlend" "RHindHoof_IKFK.w";
connectAttr "Body_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "Head_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "Horn_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "LClosedWing_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "LForeLeg_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "LFrontCalf_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "LFrontHoof_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "LFrontIK_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "LFrontPole_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "LHindCalf_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "LHindHoof_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "LHindIK_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "LHindLeg_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "LHindPole_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "LOpendWing01_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "LOpendWing_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "LeftEar_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "Neck_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "Nose_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "RClosedWing_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "RForeLeg_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "RFrontCalf_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "RFrontHoof_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "RFrontIK_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "RFrontPole_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "RHindCalf_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "RHindHoof_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "RHindIK_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "RHindLeg_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "RHindPole_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "ROpendWing01_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "ROpendWing_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "RightEar_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "Root_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "leye_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "reye_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "Shoulders_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "Hips_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "Tail_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "BackMane_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "FrontMane_CTRL.iog" "Mare_Animation_Controls.dsm" -na;
connectAttr "MareHair_MAT.oc" "MareHairSG.ss";
connectAttr "polySurfaceShape63.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape64.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape65.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape66.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape67.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape68.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape69.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape70.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape71.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape72.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape73.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape74.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape75.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape76.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape77.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape78.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape79.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape80.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape81.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape82.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape83.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape84.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape85.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape86.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape87.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape88.iog" "MareHairSG.dsm" -na;
connectAttr "polySurfaceShape89.iog" "MareHairSG.dsm" -na;
connectAttr "MareHairSG.msg" "materialInfo2.sg";
connectAttr "MareHair_PNG.oc" "MareHair_MAT.c";
connectAttr "MareHair_PNG.ot" "MareHair_MAT.it";
connectAttr ":defaultColorMgtGlobals.cme" "MareHair_PNG.cme";
connectAttr ":defaultColorMgtGlobals.cfe" "MareHair_PNG.cmcf";
connectAttr ":defaultColorMgtGlobals.cfp" "MareHair_PNG.cmcp";
connectAttr ":defaultColorMgtGlobals.wsn" "MareHair_PNG.ws";
connectAttr "Butt_CTRL.t" "Butt_RestPosition.i3[1]";
connectAttr "Tail_CTRL.t" "Tail_RestPosition.i3[1]";
connectAttr "Mane_CTRL.t" "Mane_RestPosition.i3[1]";
connectAttr "FrontMane_CTRL.t" "FrontMane_RestPosition.i3[1]";
connectAttr "BackMane_CTRL.t" "BackMane_RestPosition.i3[1]";
connectAttr "Smeile_CTRL.t" "Smeile_RestPosition.i3[1]";
connectAttr "close_CTRL.t" "close_RestPosition.i3[1]";
connectAttr "Head_CTRL.facePose" "CommonFace_faceSwitch.ft";
connectAttr "Head_CTRL.facePose" "close_faceSwitch.ft";
connectAttr "Head_CTRL.facePose" "Smeile_faceSwitch.ft";
connectAttr "ForeLegs_CTRL.m" "ForeLegs_localSpace.i[0]";
connectAttr "ForeLegs_ZERO.m" "ForeLegs_localSpace.i[1]";
connectAttr "Shoulders_CTRL.m" "ForeLegs_localSpace.i[2]";
connectAttr "Shoulders_ZERO.m" "ForeLegs_localSpace.i[3]";
connectAttr "ForeLegs_localSpace.o" "ForeLegs_localPose.imat";
connectAttr "HindLegs_CTRL.m" "HindLegs_localSpace.i[0]";
connectAttr "HindLegs_ZERO.m" "HindLegs_localSpace.i[1]";
connectAttr "Hips_CTRL.m" "HindLegs_localSpace.i[2]";
connectAttr "Hips_ZERO.m" "HindLegs_localSpace.i[3]";
connectAttr "HindLegs_localSpace.o" "HindLegs_localPose.imat";
connectAttr "Controls.wm" "Neck_inActorSpace.i[0]";
connectAttr "Neck_CTRL.wim" "Neck_inActorSpace.i[1]";
connectAttr "Neck_inActorSpace.o" "Head_spaceRotation.imat";
connectAttr "Head_CTRL.stabilize" "Head_spaceBlend.w";
connectAttr "Head_spaceRotation.or" "Head_spaceBlend.ir2";
connectAttr "Head_CTRL.m" "Head_localSpace.i[0]";
connectAttr "Head_ZERO.m" "Head_localSpace.i[1]";
connectAttr "Head_localSpace.o" "Head_localPose.imat";
connectAttr "LFrontHoof_IKFK.or" "LFrontHoof_angle.ir";
connectAttr "LFrontHoof_angle.omat" "LFrontHoof_normal.m";
connectAttr "LFrontHoof_minX.ocr" "LFrontHoof_lowestCorner.i1[0]";
connectAttr "LFrontHoof_minY.ocr" "LFrontHoof_lowestCorner.i1[1]";
connectAttr "LFrontHoof_minZ.ocr" "LFrontHoof_lowestCorner.i1[2]";
connectAttr "LFrontHoof_soleLevel.o" "LFrontHoof_lowestCorner.i1[3]";
connectAttr "LFrontHoof_normal.ox" "LFrontHoof_rangeX.i1x";
connectAttr "LFrontHoof_normal.ox" "LFrontHoof_rangeX.i1y";
connectAttr "LFrontHoof_rangeX.ox" "LFrontHoof_minX.ft";
connectAttr "LFrontHoof_rangeX.oy" "LFrontHoof_minX.st";
connectAttr "LFrontHoof_rangeX.ox" "LFrontHoof_minX.ctr";
connectAttr "LFrontHoof_rangeX.oy" "LFrontHoof_minX.cfr";
connectAttr "LFrontHoof_normal.oy" "LFrontHoof_rangeY.i1x";
connectAttr "LFrontHoof_normal.oy" "LFrontHoof_rangeY.i1y";
connectAttr "LFrontHoof_rangeY.ox" "LFrontHoof_minY.ft";
connectAttr "LFrontHoof_rangeY.oy" "LFrontHoof_minY.st";
connectAttr "LFrontHoof_rangeY.ox" "LFrontHoof_minY.ctr";
connectAttr "LFrontHoof_rangeY.oy" "LFrontHoof_minY.cfr";
connectAttr "LFrontHoof_normal.oz" "LFrontHoof_rangeZ.i1x";
connectAttr "LFrontHoof_normal.oz" "LFrontHoof_rangeZ.i1y";
connectAttr "LFrontHoof_rangeZ.ox" "LFrontHoof_minZ.ft";
connectAttr "LFrontHoof_rangeZ.oy" "LFrontHoof_minZ.st";
connectAttr "LFrontHoof_rangeZ.ox" "LFrontHoof_minZ.ctr";
connectAttr "LFrontHoof_rangeZ.oy" "LFrontHoof_minZ.cfr";
connectAttr "LFrontHoof_CTRL.sy" "LFrontHoof_soleLevel.i1";
connectAttr "LFrontHoof_lowestCorner.o1" "LFrontHoof_depth.ipr";
connectAttr "LFrontHoof_depth.opr" "LFrontHoof_amount.i1";
connectAttr "LFrontIK_CTRL.hoofFit" "LFrontHoof_amount.i2";
connectAttr "LFrontHoof_normal.o" "LFrontHoof_seam.i1";
connectAttr "LFrontHoof_amount.o" "LFrontHoof_seam.i2x";
connectAttr "LFrontHoof_amount.o" "LFrontHoof_seam.i2y";
connectAttr "LFrontHoof_amount.o" "LFrontHoof_seam.i2z";
connectAttr "LFrontCalf_IKFK.or" "LFrontCalf_frame.ir";
connectAttr "LFrontCalf_CTRL.s" "LFrontCalf_frame.is";
connectAttr "LFrontHoof_seam.o" "LFrontCalf_return.i1";
connectAttr "LFrontCalf_frame.omat" "LFrontCalf_return.m";
connectAttr "LFrontCalf_return.o" "LFrontCalf_ikPin.i1";
connectAttr "LFrontCalf_invert.o" "LFrontCalf_ikPin.i2x";
connectAttr "LFrontCalf_invert.o" "LFrontCalf_ikPin.i2y";
connectAttr "LFrontCalf_invert.o" "LFrontCalf_ikPin.i2z";
connectAttr "LFrontIK_CTRL.ikBlend" "LFrontCalf_invert.i1";
connectAttr "LHindHoof_IKFK.or" "LHindHoof_angle.ir";
connectAttr "LHindHoof_angle.omat" "LHindHoof_normal.m";
connectAttr "LHindHoof_minX.ocr" "LHindHoof_lowestCorner.i1[0]";
connectAttr "LHindHoof_minY.ocr" "LHindHoof_lowestCorner.i1[1]";
connectAttr "LHindHoof_minZ.ocr" "LHindHoof_lowestCorner.i1[2]";
connectAttr "LHindHoof_soleLevel.o" "LHindHoof_lowestCorner.i1[3]";
connectAttr "LHindHoof_normal.ox" "LHindHoof_rangeX.i1x";
connectAttr "LHindHoof_normal.ox" "LHindHoof_rangeX.i1y";
connectAttr "LHindHoof_rangeX.ox" "LHindHoof_minX.ft";
connectAttr "LHindHoof_rangeX.oy" "LHindHoof_minX.st";
connectAttr "LHindHoof_rangeX.ox" "LHindHoof_minX.ctr";
connectAttr "LHindHoof_rangeX.oy" "LHindHoof_minX.cfr";
connectAttr "LHindHoof_normal.oy" "LHindHoof_rangeY.i1x";
connectAttr "LHindHoof_normal.oy" "LHindHoof_rangeY.i1y";
connectAttr "LHindHoof_rangeY.ox" "LHindHoof_minY.ft";
connectAttr "LHindHoof_rangeY.oy" "LHindHoof_minY.st";
connectAttr "LHindHoof_rangeY.ox" "LHindHoof_minY.ctr";
connectAttr "LHindHoof_rangeY.oy" "LHindHoof_minY.cfr";
connectAttr "LHindHoof_normal.oz" "LHindHoof_rangeZ.i1x";
connectAttr "LHindHoof_normal.oz" "LHindHoof_rangeZ.i1y";
connectAttr "LHindHoof_rangeZ.ox" "LHindHoof_minZ.ft";
connectAttr "LHindHoof_rangeZ.oy" "LHindHoof_minZ.st";
connectAttr "LHindHoof_rangeZ.ox" "LHindHoof_minZ.ctr";
connectAttr "LHindHoof_rangeZ.oy" "LHindHoof_minZ.cfr";
connectAttr "LHindHoof_CTRL.sy" "LHindHoof_soleLevel.i1";
connectAttr "LHindHoof_lowestCorner.o1" "LHindHoof_depth.ipr";
connectAttr "LHindHoof_depth.opr" "LHindHoof_amount.i1";
connectAttr "LHindIK_CTRL.hoofFit" "LHindHoof_amount.i2";
connectAttr "LHindHoof_normal.o" "LHindHoof_seam.i1";
connectAttr "LHindHoof_amount.o" "LHindHoof_seam.i2x";
connectAttr "LHindHoof_amount.o" "LHindHoof_seam.i2y";
connectAttr "LHindHoof_amount.o" "LHindHoof_seam.i2z";
connectAttr "LHindCalf_IKFK.or" "LHindCalf_frame.ir";
connectAttr "LHindCalf_CTRL.s" "LHindCalf_frame.is";
connectAttr "LHindHoof_seam.o" "LHindCalf_return.i1";
connectAttr "LHindCalf_frame.omat" "LHindCalf_return.m";
connectAttr "LHindCalf_return.o" "LHindCalf_ikPin.i1";
connectAttr "LHindCalf_invert.o" "LHindCalf_ikPin.i2x";
connectAttr "LHindCalf_invert.o" "LHindCalf_ikPin.i2y";
connectAttr "LHindCalf_invert.o" "LHindCalf_ikPin.i2z";
connectAttr "LHindIK_CTRL.ikBlend" "LHindCalf_invert.i1";
connectAttr "RFrontHoof_IKFK.or" "RFrontHoof_angle.ir";
connectAttr "RFrontHoof_angle.omat" "RFrontHoof_normal.m";
connectAttr "RFrontHoof_minX.ocr" "RFrontHoof_lowestCorner.i1[0]";
connectAttr "RFrontHoof_minY.ocr" "RFrontHoof_lowestCorner.i1[1]";
connectAttr "RFrontHoof_minZ.ocr" "RFrontHoof_lowestCorner.i1[2]";
connectAttr "RFrontHoof_soleLevel.o" "RFrontHoof_lowestCorner.i1[3]";
connectAttr "RFrontHoof_normal.ox" "RFrontHoof_rangeX.i1x";
connectAttr "RFrontHoof_normal.ox" "RFrontHoof_rangeX.i1y";
connectAttr "RFrontHoof_rangeX.ox" "RFrontHoof_minX.ft";
connectAttr "RFrontHoof_rangeX.oy" "RFrontHoof_minX.st";
connectAttr "RFrontHoof_rangeX.ox" "RFrontHoof_minX.ctr";
connectAttr "RFrontHoof_rangeX.oy" "RFrontHoof_minX.cfr";
connectAttr "RFrontHoof_normal.oy" "RFrontHoof_rangeY.i1x";
connectAttr "RFrontHoof_normal.oy" "RFrontHoof_rangeY.i1y";
connectAttr "RFrontHoof_rangeY.ox" "RFrontHoof_minY.ft";
connectAttr "RFrontHoof_rangeY.oy" "RFrontHoof_minY.st";
connectAttr "RFrontHoof_rangeY.ox" "RFrontHoof_minY.ctr";
connectAttr "RFrontHoof_rangeY.oy" "RFrontHoof_minY.cfr";
connectAttr "RFrontHoof_normal.oz" "RFrontHoof_rangeZ.i1x";
connectAttr "RFrontHoof_normal.oz" "RFrontHoof_rangeZ.i1y";
connectAttr "RFrontHoof_rangeZ.ox" "RFrontHoof_minZ.ft";
connectAttr "RFrontHoof_rangeZ.oy" "RFrontHoof_minZ.st";
connectAttr "RFrontHoof_rangeZ.ox" "RFrontHoof_minZ.ctr";
connectAttr "RFrontHoof_rangeZ.oy" "RFrontHoof_minZ.cfr";
connectAttr "RFrontHoof_CTRL.sy" "RFrontHoof_soleLevel.i1";
connectAttr "RFrontHoof_lowestCorner.o1" "RFrontHoof_depth.ipr";
connectAttr "RFrontHoof_depth.opr" "RFrontHoof_amount.i1";
connectAttr "RFrontIK_CTRL.hoofFit" "RFrontHoof_amount.i2";
connectAttr "RFrontHoof_normal.o" "RFrontHoof_seam.i1";
connectAttr "RFrontHoof_amount.o" "RFrontHoof_seam.i2x";
connectAttr "RFrontHoof_amount.o" "RFrontHoof_seam.i2y";
connectAttr "RFrontHoof_amount.o" "RFrontHoof_seam.i2z";
connectAttr "RFrontCalf_IKFK.or" "RFrontCalf_frame.ir";
connectAttr "RFrontCalf_CTRL.s" "RFrontCalf_frame.is";
connectAttr "RFrontHoof_seam.o" "RFrontCalf_return.i1";
connectAttr "RFrontCalf_frame.omat" "RFrontCalf_return.m";
connectAttr "RFrontCalf_return.o" "RFrontCalf_ikPin.i1";
connectAttr "RFrontCalf_invert.o" "RFrontCalf_ikPin.i2x";
connectAttr "RFrontCalf_invert.o" "RFrontCalf_ikPin.i2y";
connectAttr "RFrontCalf_invert.o" "RFrontCalf_ikPin.i2z";
connectAttr "RFrontIK_CTRL.ikBlend" "RFrontCalf_invert.i1";
connectAttr "RHindHoof_IKFK.or" "RHindHoof_angle.ir";
connectAttr "RHindHoof_angle.omat" "RHindHoof_normal.m";
connectAttr "RHindHoof_minX.ocr" "RHindHoof_lowestCorner.i1[0]";
connectAttr "RHindHoof_minY.ocr" "RHindHoof_lowestCorner.i1[1]";
connectAttr "RHindHoof_minZ.ocr" "RHindHoof_lowestCorner.i1[2]";
connectAttr "RHindHoof_soleLevel.o" "RHindHoof_lowestCorner.i1[3]";
connectAttr "RHindHoof_normal.ox" "RHindHoof_rangeX.i1x";
connectAttr "RHindHoof_normal.ox" "RHindHoof_rangeX.i1y";
connectAttr "RHindHoof_rangeX.ox" "RHindHoof_minX.ft";
connectAttr "RHindHoof_rangeX.oy" "RHindHoof_minX.st";
connectAttr "RHindHoof_rangeX.ox" "RHindHoof_minX.ctr";
connectAttr "RHindHoof_rangeX.oy" "RHindHoof_minX.cfr";
connectAttr "RHindHoof_normal.oy" "RHindHoof_rangeY.i1x";
connectAttr "RHindHoof_normal.oy" "RHindHoof_rangeY.i1y";
connectAttr "RHindHoof_rangeY.ox" "RHindHoof_minY.ft";
connectAttr "RHindHoof_rangeY.oy" "RHindHoof_minY.st";
connectAttr "RHindHoof_rangeY.ox" "RHindHoof_minY.ctr";
connectAttr "RHindHoof_rangeY.oy" "RHindHoof_minY.cfr";
connectAttr "RHindHoof_normal.oz" "RHindHoof_rangeZ.i1x";
connectAttr "RHindHoof_normal.oz" "RHindHoof_rangeZ.i1y";
connectAttr "RHindHoof_rangeZ.ox" "RHindHoof_minZ.ft";
connectAttr "RHindHoof_rangeZ.oy" "RHindHoof_minZ.st";
connectAttr "RHindHoof_rangeZ.ox" "RHindHoof_minZ.ctr";
connectAttr "RHindHoof_rangeZ.oy" "RHindHoof_minZ.cfr";
connectAttr "RHindHoof_CTRL.sy" "RHindHoof_soleLevel.i1";
connectAttr "RHindHoof_lowestCorner.o1" "RHindHoof_depth.ipr";
connectAttr "RHindHoof_depth.opr" "RHindHoof_amount.i1";
connectAttr "RHindIK_CTRL.hoofFit" "RHindHoof_amount.i2";
connectAttr "RHindHoof_normal.o" "RHindHoof_seam.i1";
connectAttr "RHindHoof_amount.o" "RHindHoof_seam.i2x";
connectAttr "RHindHoof_amount.o" "RHindHoof_seam.i2y";
connectAttr "RHindHoof_amount.o" "RHindHoof_seam.i2z";
connectAttr "RHindCalf_IKFK.or" "RHindCalf_frame.ir";
connectAttr "RHindCalf_CTRL.s" "RHindCalf_frame.is";
connectAttr "RHindHoof_seam.o" "RHindCalf_return.i1";
connectAttr "RHindCalf_frame.omat" "RHindCalf_return.m";
connectAttr "RHindCalf_return.o" "RHindCalf_ikPin.i1";
connectAttr "RHindCalf_invert.o" "RHindCalf_ikPin.i2x";
connectAttr "RHindCalf_invert.o" "RHindCalf_ikPin.i2y";
connectAttr "RHindCalf_invert.o" "RHindCalf_ikPin.i2z";
connectAttr "RHindIK_CTRL.ikBlend" "RHindCalf_invert.i1";
connectAttr "MareBodySG.pa" ":renderPartition.st" -na;
connectAttr "MareHairSG.pa" ":renderPartition.st" -na;
connectAttr "MareBody_MAT.msg" ":defaultShaderList1.s" -na;
connectAttr "MareHair_MAT.msg" ":defaultShaderList1.s" -na;
connectAttr "defaultRenderLayer.msg" ":defaultRenderingList1.r" -na;
connectAttr "MareBody_PNG.msg" ":defaultTextureList1.tx" -na;
connectAttr "MareHair_PNG.msg" ":defaultTextureList1.tx" -na;
connectAttr "ikRPsolver.msg" ":ikSystem.sol" -na;
// End of Mare_Rig.ma
